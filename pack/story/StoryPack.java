package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;


//Storypack.json stuff
@JsonClass
public class StoryPack {

	public static final int VERSION = 1;
	@JsonField
	public int version = VERSION;
	//file names of importet backgrounds
	@JsonField(generic = String.class)
	public ArrayList<String> backgrounds = new ArrayList<>();
	@JsonField(generic = Story.class)
	public ArrayList<Story> stories = new ArrayList<>();
	@JsonClass.JCConstructor
	public StoryPack() {
	}

	//@return how many chapters use the background
	public int countBackgroundUse(String name) {
		int ans = 0;
		for (Story s : stories)
			for (StoryChapter c : s.chapters)
				if (c.background.equals(name))
					ans++;
		return ans;
	}
	/**
	 * forget a background. Chapters that used it have no background afterwardss
	 * @return how many chapters used it
	 */
	public int removeBackground(String name) {
		int ans = 0;
		for (Story s : stories)
			for (StoryChapter c : s.chapters)
				if (c.background.equals(name)) {
					c.background = "";
					ans++;
				}
		backgrounds.remove(name);
		return ans;
	}

	public Story findStory(String storyId) {
		for (Story s : stories)
			if (s.id.equals(storyId))
				return s;
		return null;
	}

	//@return prefix + smallest number not present in used
	public static String uniqueId(String prefix, Set<String> used) {
		int i = 1;
		while (used.contains(prefix + i))
			i++;
		return prefix + i;
	}

	public Story addStory(String name) {
		Set<String> used = new HashSet<>();
		for (Story s : stories)
			used.add(s.id);
		Story ans = new Story(uniqueId("s", used), name);
		stories.add(ans);
		return ans;
	}

	//sort and renumber all orders
	public void normalize() {
		for (Story s : stories)
			s.normalize();
	}
	public boolean isEmpty() {
		return stories.isEmpty() && backgrounds.isEmpty();
	}
}
