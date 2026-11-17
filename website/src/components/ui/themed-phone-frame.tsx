"use client";

import type { ComponentProps } from "react";
import { PhoneFrame } from "@/components/ui/phone-frame";
import { useAppTheme } from "@/components/app-theme";
import {
  appScreenSrc,
  appThemeLabels,
  type AppScreenKey,
} from "@/lib/app-theme";

type PhoneFrameProps = ComponentProps<typeof PhoneFrame>;

export function ThemedPhoneFrame({
  screen,
  alt,
  ...props
}: Omit<PhoneFrameProps, "src" | "alt"> & {
  screen: AppScreenKey;
  alt: string;
}) {
  const { resolved } = useAppTheme();

  return (
    <PhoneFrame
      {...props}
      src={appScreenSrc(screen, resolved)}
      alt={`${alt} (${appThemeLabels[resolved]} theme)`}
    />
  );
}
