package common.pack.story;

import common.CommonStatic;
import common.pack.Context;
import common.pack.Source;
import common.pack.Source.Workspace;
import common.pack.Source.ZipSource;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Locale;


/**
 * imported background images, saved in "maps" folder of the pack.
 * their names are listed in StoryPack.backgrounds.
 * maybe rework how regular backgrounds and custom backgrounds are stored, not high priority
 */
public class StoryBackgrounds {

	public static final String FOLDER = "maps";
	private StoryBackgrounds() {
	}
	public static boolean validName(String name) {
		if (name == null || name.isEmpty() || name.contains("/") || name.contains("\\") || name.contains(".."))
			return false;
		return isImage(name);
	}

	public static boolean isImage(String name) {
		return name.toLowerCase(Locale.ROOT).endsWith(".png");
	}

	public static File dir(Workspace ws) {
		return CommonStatic.ctx.getWorkspaceFile("./" + ws.id + "/" + FOLDER);
	}

	public static File file(Workspace ws, String name) {
		return new File(dir(ws), name);
	}

	//@return a stream of the background, null if the pack does not have it.
	public static InputStream open(Source src, String name) throws Exception {
		if (!validName(name))
			return null;
		if (src instanceof Workspace) {
			File f = file((Workspace) src, name);
			return f.isFile() ? new FileInputStream(f) : null;
		}
		if (src instanceof ZipSource) {
			if (((ZipSource) src).zip.tree.find("./" + FOLDER + "/" + name) == null)
				return null;
			return src.streamFile("./" + FOLDER + "/" + name);
		}
		return null;
	}

	//@return the file name with a few exceptions
	public static String cleanName(String raw) {
		String n = raw == null ? "" : raw.trim();
		int slash = Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\'));
		if (slash >= 0)
			n = n.substring(slash + 1);
		n = n.replaceAll("[^A-Za-z0-9._ -]", "_").replace("..", "_");
		return n.isEmpty() ? "background.png" : n;
	}

	/**
	 * duplicate name handling
	 * @param taken names that are already used (compared without caring about upper and lower case)
	 * @return the name, or name_2, name_3 ... in front of the extension if it is taken
	 */
	public static String uniqueName(String raw, Collection<String> taken) {
		String name = cleanName(raw);
		int dot = name.lastIndexOf('.');
		String base = dot < 0 ? name : name.substring(0, dot), ext = dot < 0 ? "" : name.substring(dot);
		String ans = name;
		for (int i = 2; contains(taken, ans); i++)
			ans = base + "_" + i + ext;
		return ans;
	}

	private static boolean contains(Collection<String> taken, String name) {
		for (String t : taken)
			if (t.equalsIgnoreCase(name))
				return true;
		return false;
	}

	/**
	 * copies an image into the maps folder of the pack
	 * @param taken names of the backgrounds that exist already, the new one gets a different name
	 * @return the name it has in the maps folder
	 */
	public static String importFile(Workspace ws, File src, Collection<String> taken) throws IOException {
		String name = uniqueName(src.getName(), taken);
		if (!isImage(name))
			throw new IOException("not a png file: " + src.getName());
		File dst = file(ws, name);
		Context.check(dst);
		Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
		return name;
	}
	//@return true if the file is gone afterwards
	public static boolean delete(Workspace ws, String name) {
		if (!validName(name))
			return false;
		File f = file(ws, name);
		return !f.exists() || f.delete();
	}
}
