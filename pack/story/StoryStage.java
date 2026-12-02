package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;
import common.pack.Identifier;
import common.util.stage.Stage;


@JsonClass
public class StoryStage {

	// you know what an ID is
	@JsonField
	public String id = "";
	//display name, if empty the name of the referenced stage is used. (currently unnused)
	@JsonField
	public String name = "";
	//text shown before the stage starts, may be empty
	@JsonField
	public String intro = "";
	//position inside the chapter, lower comes first. Independent of id
	@JsonField
	public int order = 0;
	//position on the chapter background in pixels, origin is top left cornerr. the point is the center of the stage marker
	@JsonField
	public int x = 0, y = 0;
	//stage to be played, null while not chosen in the editor
	@JsonField
	public Identifier<Stage> stage;

	@JsonClass.JCConstructor
	public StoryStage() {
	}

	public StoryStage(String id, String name) {
		this.id = id;
		this.name = name;
	}

	@Override
	public String toString() {
		return name.isEmpty() ? id : name;
	}
}
