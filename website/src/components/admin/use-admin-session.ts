"use client";

import { useCallback, useEffect, useState } from "react";
import {
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signInWithPopup,
  signOut as firebaseSignOut,
  type User,
} from "firebase/auth";
import { adminApi, AdminApiError, type AdminIdentity } from "@/lib/admin/api";
import { firebaseConfigured, getFirebaseAuth } from "@/lib/admin/firebase";

export type AdminPhase =
  | "loading"
  | "unconfigured"
  | "signedOut"
  | "checking"
  | "authorized"
  | "denied"
  | "error";

export interface AdminSession {
  phase: AdminPhase;
  user: User | null;
  identity: AdminIdentity | null;
  error: string | null;
  signInWithGoogle: () => Promise<void>;
  signInWithEmail: (email: string, password: string) => Promise<void>;
  signOut: () => Promise<void>;
  reload: () => void;
}

export function useAdminSession(): AdminSession {
  const [phase, setPhase] = useState<AdminPhase>(() =>
    firebaseConfigured() ? "loading" : "unconfigured",
  );
  const [user, setUser] = useState<User | null>(null);
  const [identity, setIdentity] = useState<AdminIdentity | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    if (!firebaseConfigured()) return;

    let cancelled = false;
    const auth = getFirebaseAuth();
    const unsubscribe = onAuthStateChanged(auth, async (nextUser) => {
      if (cancelled) return;
      if (!nextUser) {
        setUser(null);
        setIdentity(null);
        setError(null);
        setPhase("signedOut");
        return;
      }

      setUser(nextUser);
      setPhase("checking");
      setError(null);
      try {
        const token = await nextUser.getIdToken();
        const me = await adminApi(token).me();
        if (cancelled) return;
        setIdentity(me);
        setPhase("authorized");
      } catch (caught) {
        if (cancelled) return;
        if (caught instanceof AdminApiError && (caught.status === 401 || caught.status === 403)) {
          setPhase("denied");
          setError(caught.message);
        } else {
          setPhase("error");
          setError(caught instanceof Error ? caught.message : "Unable to verify admin access.");
        }
      }
    });

    return () => {
      cancelled = true;
      unsubscribe();
    };
  }, [attempt]);

  const signInWithGoogle = useCallback(async () => {
    setError(null);
    try {
      await signInWithPopup(getFirebaseAuth(), new GoogleAuthProvider());
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Google sign-in failed.");
    }
  }, []);

  const signInWithEmail = useCallback(async (email: string, password: string) => {
    setError(null);
    try {
      await signInWithEmailAndPassword(getFirebaseAuth(), email, password);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Email sign-in failed.");
    }
  }, []);

  const signOut = useCallback(async () => {
    try {
      await firebaseSignOut(getFirebaseAuth());
    } catch {
      // The auth listener still clears local state on success paths.
    }
  }, []);

  const reload = useCallback(() => setAttempt((value) => value + 1), []);

  return {
    phase,
    user,
    identity,
    error,
    signInWithGoogle,
    signInWithEmail,
    signOut,
    reload,
  };
}
