package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;
import common.pack.Identifier;
import common.util.stage.Stage;
import common.util.stage.StageMap;
import common.util.unit.Form;
import common.util.unit.Unit;

import java.util.*;

/**
 * lists chapters. Chapter n+1 unlocks when chapter n is fully cleared.
 * A map and a stage can each be used only once per story.
 */
@JsonClass
public class Story {

	 //compare two identifiers by content
	 public static boolean sameId(Identifier<?> a, Identifier<?> b) {
		if (a == null || b == null)
			return a == b;
		return a.cls == b.cls && a.id == b.id && Objects.equals(a.pack, b.pack);
	}

	@JsonField
	public String id = "";

	@JsonField
	public String name = "";

	// the unit shown on the map instead of the first unit of the lineup. null if none
	@JsonField
	public Identifier<Unit> iconUnit;

	// form of that unit, counted from 0
	@JsonField
	public int iconForm = 0;

	@JsonField(generic = StoryChapter.class)
	public ArrayList<StoryChapter> chapters = new ArrayList<>();

	@JsonClass.JCConstructor
	public Story() {
	}

	public Story(String id, String name) {
		this.id = id;
		this.name = name;
	}

	//@return the form chosen as the player icon, null if none was chosen or it does not exist anymore
	public Form getIcon() {
		if (iconUnit == null)
			return null;
		try {
			Unit u = iconUnit.get();
			if (u == null || u.forms == null || u.forms.length == 0)
				return null;
			return u.forms[Math.max(0, Math.min(iconForm, u.forms.length - 1))];
		} catch (Exception e) {
			return null;
		}
	}

	//set the player icon, null to use the lineup again
	public void setIcon(Form f) {
		iconUnit = f == null ? null : f.uid;
		iconForm = f == null ? 0 : f.fid;
	}

	public StoryChapter findChapter(String chapterId) {
		for (StoryChapter c : chapters)
			if (c.id.equals(chapterId))
				return c;
		return null;
	}

	public boolean isMapUsed(Identifier<StageMap> m) {
		for (StoryChapter c : chapters)
			if (sameId(c.map, m))
				return true;
		return false;
	}

	public boolean isStageUsed(Identifier<Stage> st) {
		for (StoryChapter c : chapters)
			for (StoryStage s : c.stages)
				if (sameId(s.stage, st))
					return true;
		return false;
	}

	//make a new empty chapter
	public StoryChapter addChapter(Identifier<StageMap> m, String chapterName) {
		if (m == null || isMapUsed(m))
			return null;
		Set<String> used = new HashSet<>();
		for (StoryChapter c : chapters)
			used.add(c.id);
		StoryChapter ans = new StoryChapter(StoryPack.uniqueId("c", used), chapterName);
		ans.map = m;
		ans.order = chapters.size();
		chapters.add(ans);
		normalize();
		return ans;
	}

	// add stage to the end of a chapter
	public StoryStage addStage(StoryChapter c, Identifier<Stage> st) {
		if (!chapters.contains(c) || st == null || !c.owns(st) || isStageUsed(st))
			return null;
		StoryStage ans = new StoryStage(c.newStageId(), "");
		ans.stage = st;
		ans.order = c.stages.size();
		c.stages.add(ans);
		c.normalize();
		return ans;
	}


	// stage order for chapters
	public void normalize() {
		chapters.sort(Comparator.comparingInt(c -> c.order));
		for (int i = 0; i < chapters.size(); i++) {
			chapters.get(i).order = i;
			chapters.get(i).normalize();
		}
	}

	//move chapter it just kinda works
	public boolean moveChapter(StoryChapter c, int delta) {
		normalize();
		int i = chapters.indexOf(c);
		int j = i + delta;
		if (i < 0 || j < 0 || j >= chapters.size())
			return false;
		chapters.set(i, chapters.get(j));
		chapters.set(j, c);
		for (int k = 0; k < chapters.size(); k++)
			chapters.get(k).order = k;
		return true;
	}


	// feedback for user
	public List<String> validate() {
		List<String> ans = new ArrayList<>();
		Set<String> chIds = new HashSet<>();
		for (int i = 0; i < chapters.size(); i++) {
			StoryChapter c = chapters.get(i);
			if (!chIds.add(c.id))
				ans.add("duplicate chapter id " + c.id);
			if (c.map == null)
				ans.add("chapter " + c + " has no map");
			for (int j = 0; j < i; j++)
				if (c.map != null && sameId(chapters.get(j).map, c.map))
					ans.add("map of chapter " + c + " is already used by chapter " + chapters.get(j));
			Set<String> stIds = new HashSet<>();
			for (StoryStage s : c.stages) {
				if (!stIds.add(s.id))
					ans.add("duplicate stage id " + s.id + " in chapter " + c);
				if (s.stage == null)
					ans.add("stage " + s + " in chapter " + c + " has no stage");
				else if (!c.owns(s.stage))
					ans.add("stage " + s + " is not part of the map of chapter " + c);
			}
		}
		List<Identifier<Stage>> seen = new ArrayList<>();
		for (StoryChapter c : chapters)
			for (StoryStage s : c.stages) {
				if (s.stage == null)
					continue;
				for (Identifier<Stage> o : seen)
					if (sameId(o, s.stage)) {
						ans.add("stage " + s + " is used more than once");
						break;
					}
				seen.add(s.stage);
			}
		return ans;
	}

	@Override
	public String toString() {
		return name.isEmpty() ? id : name;
	}
}
