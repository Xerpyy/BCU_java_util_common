package common.pack.story;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import common.CommonStatic;
import common.io.json.JsonDecoder;
import common.io.json.JsonEncoder;
import common.pack.Context;
import common.pack.PackData.UserPack;
import common.pack.Source;
import common.pack.Source.Workspace;
import common.pack.Source.ZipSource;

import java.io.*;
import java.nio.charset.StandardCharsets;


//Reads and writes Storypack.json. DO NOT TOUCH THE REGULAR PACK.JSON OR YOU EXPLODE
public class StoryIO {

	public static final String FILE_NAME = "Storypack.json";

	//read from a stream, stream is not closed
	public static StoryPack read(InputStream is) throws IOException {
		Reader r = new InputStreamReader(is, StandardCharsets.UTF_8);
		JsonElement elem = JsonParser.parseReader(r);
		if (elem == null || !elem.isJsonObject())
			throw new IOException(FILE_NAME + " does not contain a json object");
		StoryPack sp = JsonDecoder.decode(elem, StoryPack.class);
		if (sp == null)
			throw new IOException("failed to decode " + FILE_NAME);
		sp.normalize();
		return sp;
	}

	public static StoryPack read(File f) throws IOException {
		try (InputStream is = new FileInputStream(f)) {
			return read(is);
		}
	}

	/**
	 * read from the pack's source, works for both workspace and zip packs (i hope, not tested yet).
	 * @return null if the pack has no Storypack.json
	 */
	public static StoryPack read(Source src) throws Exception {
		if (src instanceof Workspace) {
			File f = file((Workspace) src);
			if (!f.exists() || f.length() == 0)
				return null;
			return read(f);
		}
		if (src instanceof ZipSource && ((ZipSource) src).zip.tree.find("./" + FILE_NAME) == null)
			return null;
		try (InputStream is = src.streamFile("./" + FILE_NAME)) {
			return is == null ? null : read(is);
		} catch (FileNotFoundException | java.nio.file.NoSuchFileException e) {
			return null;
		}
	}

	public static StoryPack read(UserPack pack) throws Exception {
		return read(pack.source);
	}

	public static void write(StoryPack sp, OutputStream os) throws IOException {
		sp.normalize();
		Writer w = new OutputStreamWriter(os, StandardCharsets.UTF_8);
		w.write(JsonEncoder.encode(sp).toString());
		w.flush();
	}

	public static void write(StoryPack sp, File f) throws IOException {
		Context.check(f);
		try (OutputStream os = new FileOutputStream(f)) {
			write(sp, os);
		}
	}

	 //write into the workspace folder of the pack, next to pack.json
	public static void write(StoryPack sp, Workspace ws) throws IOException {
		write(sp, file(ws));
	}

	public static File file(Workspace ws) {
		return CommonStatic.ctx.getWorkspaceFile("./" + ws.id + "/" + FILE_NAME);
	}
}
