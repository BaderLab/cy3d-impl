package org.baderlab.cy3d.internal;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.osgi.framework.BundleContext;


/**
 * For LWJGL to find the platform native libraries they must be unpacked from this 
 * bundle jar to the file system. Then we must tell LWJGL where to find them.
 */
public class LwjglInitializer {
	
	public static final String LWJGL_VERSION = "3.4.1";
	
	
	private LwjglInitializer() {}
	
	public static void initialize(BundleContext bc) throws IOException {
		var platform = PlatformDetector.getPlatform();
		
		var storageArea = getOSGIStorageArea(bc);
		System.out.println("Cy3D - bundle storage area: " + storageArea);
		// Tell LWJGL where to find the native libraries.
//		Configuration.SHARED_LIBRARY_EXTRACT_DIRECTORY.set(storageArea);
		System.setProperty("org.lwjgl.librarypath", storageArea);
		
		String lwjglJar;
		String lwjglLib;
		String lwjglOpenglJar;
		String lwjglOpenglLib;
		String lwjglOpenglesJar;
		String lwjglOpenglesLib;
		
		switch(platform) {
			case LINUX:
				lwjglJar = "lwjgl-" + LWJGL_VERSION + "-natives-linux.jar";
				lwjglLib = "linux/x64/org/lwjgl/liblwjgl.so";
				
				lwjglOpenglJar = "lwjgl-opengl-" + LWJGL_VERSION + "-natives-linux.jar";
				lwjglOpenglLib = "linux/x64/org/lwjgl/opengl/liblwjgl_opengl.so";
				
				lwjglOpenglesJar = "lwjgl-opengles-" + LWJGL_VERSION + "-natives-linux.jar";
				lwjglOpenglesLib = "linux/x64/org/lwjgl/opengles/liblwjgl_opengles.so";
				break;
				
			case MAC_APPLE_SILICON:
				lwjglJar = "lwjgl-" + LWJGL_VERSION + "-natives-macos-arm64.jar";
				lwjglLib = "macos/arm64/org/lwjgl/liblwjgl.dylib";
				
				lwjglOpenglJar = "lwjgl-opengl-" + LWJGL_VERSION + "-natives-macos-arm64.jar";
				lwjglOpenglLib = "macos/arm64/org/lwjgl/opengl/liblwjgl_opengl.dylib";
				
				lwjglOpenglesJar = "lwjgl-opengles-" + LWJGL_VERSION + "-natives-macos-arm64.jar";
				lwjglOpenglesLib = "macos/arm64/org/lwjgl/opengles/liblwjgl_opengles.dylib";
				break;
				
			case MAC_INTEL:
				lwjglJar = "lwjgl-" + LWJGL_VERSION + "-natives-macos.jar";
				lwjglLib = "macos/x64/org/lwjgl/liblwjgl.dylib";
				
				lwjglOpenglJar = "lwjgl-opengl-" + LWJGL_VERSION + "-natives-macos.jar";
				lwjglOpenglLib = "macos/x64/org/lwjgl/opengl/liblwjgl_opengl.dylib";
				
				lwjglOpenglesJar = "lwjgl-opengles-" + LWJGL_VERSION + "-natives-macos.jar";
				lwjglOpenglesLib = "macos/x64/org/lwjgl/opengles/liblwjgl_opengles.dylib";
				break;
				
			case WINDOWS:
				lwjglJar = "lwjgl-" + LWJGL_VERSION + "-natives-windows.jar";
				lwjglLib = "windows/x64/org/lwjgl/lwjgl.dll";
				
				lwjglOpenglJar = "lwjgl-opengl-" + LWJGL_VERSION + "-natives-windows.jar";
				lwjglOpenglLib = "windows/x64/org/lwjgl/opengl/lwjgl_opengl.dll";
				
				lwjglOpenglesJar = "lwjgl-opengles-" + LWJGL_VERSION + "-natives-windows.jar";
				lwjglOpenglesLib = "windows/x64/org/lwjgl/opengles/lwjgl_opengles.dll";
				break;
				
			default:
				throw new IOException("Unsupported platform: " + PlatformDetector.getNameAndArch());
		}
		
		unpackNativeLibrary(bc, lwjglJar, lwjglLib);
		unpackNativeLibrary(bc, lwjglOpenglJar, lwjglOpenglLib);
		unpackNativeLibrary(bc, lwjglOpenglesJar, lwjglOpenglesLib);
	}
	
	
	private static void unpackNativeLibrary(BundleContext bc, String jarFile, String libPathInJarFile) throws IOException {
		// Get the bundle URL for the jar file that is contained in the bundle.
		URL jarFileURL = getJarFileURL(bc, jarFile);
		if(jarFileURL == null) {
			throw new IOException("Could not find the LWJGL native library jar file " + jarFile);
		}
		System.out.println("Cy3D - native bundle url: " + jarFileURL);
		
		
		// Copy the jar file to the persistent storage area
		var copiedJarPath = copyJarFile(jarFileURL, bc);
		
		String storageArea = getOSGIStorageArea(bc);
		var libExtractPath = Path.of(storageArea, Path.of(libPathInJarFile).getFileName().toString());

		System.out.println("Cy3D - extracting lib: " + libPathInJarFile + " to " + libExtractPath);
		extractFromFile(copiedJarPath.toPath(), libPathInJarFile, libExtractPath);
	}	
	
	@SuppressWarnings("unchecked")
	private static URL getJarFileURL(BundleContext bc, String fileName) {
		var bundle = bc.getBundle();
		List<URL> urls = Collections.list(bundle.findEntries("/", fileName, false));
		if(urls.isEmpty()) {
			return null;
		}
		return urls.get(0);
	}
	
	private static String getOSGIStorageArea(BundleContext bc) {
		File outFile = bc.getDataFile("");
		return outFile.getAbsoluteFile().getPath();
	}
	
	/**
	 * Copies the LWJGL Jar files to the OSGi persistent storage area for this bundle.
	 */
	private static File copyJarFile(URL url, BundleContext bc) throws IOException {
		String fileName = url.getPath();
		if(fileName.startsWith("/"))
			fileName = fileName.substring(1);
		File outFile = bc.getDataFile(fileName);
		
		System.out.println("Cy3D - copying " + fileName + " to " + outFile.getAbsolutePath());
		URLConnection inConnection = url.openConnection();
		copyURLToFile(inConnection, outFile);
		return outFile;
	}
	
	
	private static void copyURLToFile(URLConnection urlConnection, File targetFile) throws IOException {
		try(var in = urlConnection.getInputStream();
			var out = new FileOutputStream(targetFile)) {
			
			byte[] buff = new byte[1024];
			int bytesRead;
			while((bytesRead = in.read(buff)) != -1) {
				out.write(buff, 0, bytesRead);
			}
		}
	}
	
	private static void extractFromFile(Path jarPath, String entryName, Path outputFile) throws IOException {
        try(JarFile jar = new JarFile(jarPath.toFile())) {
            JarEntry entry = jar.getJarEntry(entryName);

            if (entry == null) {
                throw new IOException("Entry not found: " + entryName);
            }

            Files.createDirectories(outputFile.getParent());

            try (InputStream in = jar.getInputStream(entry)) {
                Files.copy(in, outputFile);
            }
        }
    }
	
}
