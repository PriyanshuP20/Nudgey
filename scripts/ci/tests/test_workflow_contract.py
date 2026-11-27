import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
WORKFLOW = ROOT / ".github/workflows/android-distribution.yml"
TEXT = WORKFLOW.read_text()


def block(start: str, end: str) -> str:
    begin = TEXT.index(start)
    finish = TEXT.index(end, begin)
    return TEXT[begin:finish]


class WorkflowContractTest(unittest.TestCase):
    def test_tag_only_trigger(self):
        self.assertIn("on:\n  push:\n    tags:\n      - 'prod-*'", TEXT)
        self.assertNotIn("pull_request:", TEXT)
        self.assertNotIn("workflow_dispatch:", TEXT)
        self.assertNotIn("branches:", TEXT)

    def test_tag_commit_branch_validation(self):
        self.assertIn("fetch-depth: 0", TEXT)
        self.assertIn("git fetch --no-tags origin '+refs/heads/*:refs/remotes/origin/*'", TEXT)
        self.assertIn("git branch -r --contains \"$GITHUB_SHA\"", TEXT)
        self.assertIn("Publish-eligible tags must be on origin/main or origin/release/*", TEXT)
        self.assertIn("Distribution tags must be on origin/main, origin/development or origin/release/*", TEXT)

    def test_expected_jobs(self):
        for job in ("validate:", "build:", "verify:", "publish:", "summary:"):
            self.assertRegex(TEXT, rf"(?m)^  {re.escape(job)}")

    def test_all_actions_are_pinned_to_commit_shas(self):
        uses = re.findall(r"^\s*uses:\s*(\S+)(?:\s+.*)?$", TEXT, re.MULTILINE)
        self.assertTrue(uses)
        for action in uses:
            with self.subTest(action=action):
                self.assertRegex(action, r"^[^@]+@[0-9a-f]{40}$")

    def test_least_privilege_permissions(self):
        self.assertIn("permissions:\n  contents: read", TEXT)

    def test_build_uses_temporary_artifact_and_verify_downloads_it(self):
        build = block("  build:", "  verify:")
        verify = block("  verify:", "  publish:")
        self.assertIn("temp_artifact: ${{ steps.temp_artifact.outputs.name }}", build)
        self.assertIn("name: ${{ steps.temp_artifact.outputs.name }}", build)
        self.assertIn("name: ${{ needs.build.outputs.temp_artifact }}", verify)
        self.assertIn("needs.build.outputs.temp_artifact", verify)

    def test_publish_is_fail_closed_and_closed_testing_only(self):
        publish = block("  publish:", "  summary:")
        self.assertIn("environment: google-play-closed-testing", publish)
        self.assertIn("needs.validate.outputs.publish_eligible == 'true'", publish)
        self.assertIn("needs.verify.result == 'success'", publish)
        self.assertIn("cancel-in-progress: false", publish)
        self.assertIn("tracks: ${{ vars.GOOGLE_PLAY_CLOSED_TRACK }}", publish)
        self.assertIn("status: completed", publish)
        self.assertNotIn("tracks: production", publish)
        self.assertNotIn("track: production", publish)
        self.assertIn("google-github-actions/auth@", publish)
        self.assertIn("r0adkll/upload-google-play@", publish)
        self.assertIn("EXPECTED_PACKAGE", publish)
        self.assertIn("GOOGLE_PLAY_PACKAGE_NAME does not match", publish)
        self.assertIn("serviceAccountJson: ${{ steps.auth.outputs.credentials_file_path }}", publish)
        self.assertNotIn("serviceAccountJsonPlainText", publish)

    def test_service_account_is_only_in_publish_job(self):
        before_publish, publish = TEXT.split("  publish:", 1)
        self.assertNotIn("GOOGLE_PLAY_SERVICE_ACCOUNT_JSON", before_publish)
        self.assertIn("GOOGLE_PLAY_SERVICE_ACCOUNT_JSON", publish)

    def test_signing_secrets_are_only_in_release_signed_step(self):
        before_signing = TEXT[: TEXT.index("      - name: Prepare release signing")]
        self.assertNotIn("NUDGEY_RELEASE_STORE_BASE64", before_signing)
        signing_step = block(
            "      - name: Prepare release signing",
            "      - name: Run quality gates",
        )
        self.assertIn(
            "if: needs.validate.outputs.signing == 'signed' && needs.validate.outputs.build_type == 'release'",
            signing_step,
        )
        self.assertIn("NUDGEY_RELEASE_STORE_BASE64", signing_step)
        self.assertIn("rm -f \"$RUNNER_TEMP/nudgey-upload-keystore\"", TEXT)

    def test_verification_uses_content_and_checksum(self):
        self.assertIn("verify_android_artifact.py", TEXT)
        self.assertIn("--expected-cert-sha256", TEXT)
        self.assertIn("SHA256SUMS", TEXT)
        self.assertIn("metadata.json", TEXT)

    def test_summary_always_runs(self):
        summary = TEXT[TEXT.index("  summary:"):]
        self.assertIn("if: always()", summary)
        self.assertIn("GITHUB_STEP_SUMMARY", summary)
        self.assertIn("Tester availability", summary)


if __name__ == "__main__":
    unittest.main()
