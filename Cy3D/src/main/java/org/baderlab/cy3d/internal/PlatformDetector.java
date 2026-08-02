package org.baderlab.cy3d.internal;

public class PlatformDetector {

	public enum Platform {
		WINDOWS, MAC_INTEL, MAC_APPLE_SILICON, LINUX, UNKNOWN
	}

	public static Platform getPlatform() {
		String os = getOSName();
		String arch = getOSArch();

		if (os.contains("win")) {
			return Platform.WINDOWS;
		}

		if (os.contains("mac")) {
			if (arch.equals("aarch64") || arch.equals("arm64")) {
				return Platform.MAC_APPLE_SILICON;
			} else {
				return Platform.MAC_INTEL;
			}
		}

		if (os.contains("linux")) {
			return Platform.LINUX;
		}

		return Platform.UNKNOWN;
	}

	public static String getOSName() {
		return System.getProperty("os.name").toLowerCase();
	}
	
	public static String getOSArch() {
		return System.getProperty("os.arch").toLowerCase();
	}
	
	public static String getNameAndArch() {
		return getOSName() + " " + getOSArch();
	}
}
