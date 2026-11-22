import SwiftUI
import NudgeyForestShared

/// Read-only stub: renders shared Kotlin state, not a native forest renderer.
struct ForestStubView: View {
    var ledger: String? = nil
    @State private var summary: ForestSummary? = nil
    @State private var loadError: String? = nil
    var body: some View {
        VStack(spacing: 18) {
            Image(systemName: "leaf.fill").font(.system(size: 64)).foregroundStyle(.green)
            Text("Your Focus Tree").font(.largeTitle.bold())
            if let s = summary {
                Text("\(s.growingSpecies) · \(s.growthStage)")
                ProgressView(value: Double(s.progressPercent), total: 100).tint(.green)
                Text("\(s.treeCount) fully grown · \(s.sessions) sessions")
                Text("\(s.seconds / 60) minutes focused")
            } else { Text(loadError ?? "Loading…") }
            Text("iOS preview · Living renderer coming in a later implementation")
                .font(.footnote).foregroundStyle(.secondary)
        }.padding(28).task(id: ledger) {
            let bridge = ForestBridge()
            if let ledger = ledger {
                summary = bridge.trySummaryFromLedger(ledger: ledger)
                loadError = summary == nil ? "Forest data could not be read." : nil
            } else {
                summary = bridge.emptySummary()
                loadError = nil
            }
        }
    }
}
