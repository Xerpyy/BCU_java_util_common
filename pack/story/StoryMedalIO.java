package common.pack.story;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import common.CommonStatic;
import common.io.json.JsonDecoder;
import common.io.json.JsonEncoder;
import common.pack.Context;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;


//Reads and writes user/savedata/story/PACKID_STORYID_MEDAL.medal
public class StoryMedalIO {

	private static final byte[] SECRET = "BCU-StoryMode-medals-v1".getBytes(StandardCharsets.UTF_8);

	private static final int IV_LEN = 12, TAG_BITS = 128;

	public static File file(String packId, String storyId) {
		return CommonStatic.ctx.getUserFile(StorySaveIO.FOLDER + StorySaveIO.safe(packId) + "_" + StorySaveIO.safe(storyId) + "_MEDAL.medal");
	}

	private static SecretKeySpec key(String packId, String storyId) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		md.update(SECRET);
		md.update((packId + "\n" + storyId).getBytes(StandardCharsets.UTF_8));
		return new SecretKeySpec(md.digest(), "AES");
	}

	static byte[] encrypt(String packId, String storyId, byte[] plain) throws Exception {
		byte[] iv = new byte[IV_LEN];
		new SecureRandom().nextBytes(iv);
		Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
		c.init(Cipher.ENCRYPT_MODE, key(packId, storyId), new GCMParameterSpec(TAG_BITS, iv));
		byte[] enc = c.doFinal(plain);
		byte[] ans = Arrays.copyOf(iv, IV_LEN + enc.length);
		System.arraycopy(enc, 0, ans, IV_LEN, enc.length);
		return ans;
	}

	static byte[] decrypt(String packId, String storyId, byte[] data) throws Exception {
		if (data.length <= IV_LEN)
			throw new IOException("medal file too short");
		Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
		c.init(Cipher.DECRYPT_MODE, key(packId, storyId), new GCMParameterSpec(TAG_BITS, Arrays.copyOf(data, IV_LEN)));
		return c.doFinal(data, IV_LEN, data.length - IV_LEN);
	}

	//@return null if there is no medal file yet
	public static StoryMedalSave read(String packId, String storyId) throws Exception {
		File f = file(packId, storyId);
		if (!f.isFile() || f.length() == 0)
			return null;
		String str = new String(decrypt(packId, storyId, Files.readAllBytes(f.toPath())), StandardCharsets.UTF_8);
		JsonElement elem = JsonParser.parseString(str);
		if (elem == null || !elem.isJsonObject())
			throw new IOException(f.getName() + " does not contain a json object");
		StoryMedalSave ans = JsonDecoder.decode(elem, StoryMedalSave.class);
		if (ans == null)
			throw new IOException("failed to decode " + f.getName());
		ans.pack = packId;
		ans.story = storyId;
		return ans;
	}

	//no file: new one. Edited or broken file: kept as .broken and a new one is made, same rules as regular save
	public static StoryMedalSave load(String packId, String storyId) {
		try {
			StoryMedalSave ans = read(packId, storyId);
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
		return new StoryMedalSave(packId, storyId);
	}

	public static void write(StoryMedalSave save) throws IOException {
		File f = file(save.pack, save.story);
		Context.check(f);
		try {
			byte[] plain = JsonEncoder.encode(save).toString().getBytes(StandardCharsets.UTF_8);
			Files.write(f.toPath(), encrypt(save.pack, save.story, plain));
		} catch (IOException e) {
			throw e;
		} catch (Exception e) {
			throw new IOException(e);
		}
	}
}
