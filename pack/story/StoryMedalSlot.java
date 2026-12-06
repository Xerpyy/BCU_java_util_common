package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;


//one medal assigned to a stage in the medal editor
@JsonClass
public class StoryMedalSlot {

	//one of StoryMedal.TYPES
	@JsonField
	public String type = "";
	//the X of the medal (units, money, frames). Ignored by medals without a value
	@JsonField
	public int value = 0;

	@JsonClass.JCConstructor
	public StoryMedalSlot() {
	}

	public StoryMedalSlot(String type, int value) {
		this.type = type;
		this.value = value;
	}
}
