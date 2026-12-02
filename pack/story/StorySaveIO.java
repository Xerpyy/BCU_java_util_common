package common.pack.story;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import common.CommonStatic;
import common.io.json.JsonDecoder;
import common.io.json.JsonEncoder;
import common.pack.Context;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;


//Reads and writes user/savedata/story/PACKID_STORYID.json
public class StorySaveIO {

	public static final String FOLDER = "savedata/story/";


	//keep file names safe and comfy
	static String safe(String str) {
		StringBuilder sb = new StringBuilder();
		for (char c : str.toCharArray())
			sb.append(Character.isLetterOrDigit(c) || c == '-' || c == '.' ? c : '_');
		return sb.toString();
	}

	public static File file(String packId, String storyId) {
		return CommonStatic.ctx.getUserFile(FOLDER + safe(packId) + "_" + safe(storyId) + ".json");
	}

	//@return null if there is no save file yet
	public static StorySave read(String packId, String storyId) throws IOException {
		File f = file(packId, storyId);
		if (!f.isFile() || f.length() == 0)
			return null;
		try (Reader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
			JsonElement elem = JsonParser.parseReader(r);
			if (elem == null || !elem.isJsonObject())
				throw new IOException(f.getName() + " does not contain a json object");
			StorySave ans = JsonDecoder.decode(elem, StorySave.class);
			if (ans == null)
				throw new IOException("failed to decode " + f.getName());
			ans.pack = packId;
			ans.story = storyId;
			return ans;
		}
	}
	/**
	* Save handling. No save, create a new save file.
	 * Save file somehow breaks?
	 * We make a .broken and give the user a new save file so BCU doesn't blow up
	 */
	public static StorySave load(String packId, String storyId) {
		try {
			StorySave ans = read(packId, storyId);
			if (ans != null)
				return ans;
		} catch (Exception e) {
			e.printStackTrace();
			File f = file(packId, storyId);
			try {
				Files.move(f.toPath(), new File(f.getPath() + ".broken").toPath(), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		}
		return new StorySave(packId, storyId);
	}

	public static void write(StorySave save) throws IOException {
		File f = file(save.pack, save.story);
		Context.check(f);
		try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
			w.write(JsonEncoder.encode(save).toString());
		}
	}
}
