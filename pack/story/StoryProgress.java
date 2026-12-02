package common.pack.story;

/**
 * Unlock rules of a story, on top of a save:
 * the first stage of the first chapter is unlocked
 * a stage unlocks when the stage before it in its chapter is cleared
 * a chapter unlocks when all chapters before it are complete
 * a chapter is complete when all its stages are cleared, a chapter without stages is complete
 */
public class StoryProgress {

	public final Story story;

	public final StorySave save;

	//probably obsolete but im too lazy to remove
	public boolean unlockAll = false;

	public StoryProgress(Story story, StorySave save) {
		this.story = story;
		this.save = save;
	}

	public boolean isCleared(StoryChapter c, StoryStage s) {
		return save.isCleared(c.id, s.id);
	}

	public boolean isChapterComplete(StoryChapter c) {
		for (StoryStage s : c.stages)
			if (!isCleared(c, s))
				return false;
		return true;
	}

	//@param ind index of the chapter in the story
	public boolean isChapterUnlocked(int ind) {
		if (ind < 0 || ind >= story.chapters.size())
			return false;
		if (unlockAll)
			return true;
		for (int i = 0; i < ind; i++)
			if (!isChapterComplete(story.chapters.get(i)))
				return false;
		return true;
	}

	//chapters unlock order,unlocked ones are always the first n
	public int unlockedChapterCount() {
		int n = 0;
		while (isChapterUnlocked(n))
			n++;
		return n;
	}

	//@param ind index of the stage in its chapter
	public boolean isStageUnlocked(StoryChapter c, int ind) {
		int ci = story.chapters.indexOf(c);
		if (ci < 0 || ind < 0 || ind >= c.stages.size() || !isChapterUnlocked(ci))
			return false;
		return unlockAll || ind == 0 || isCleared(c, c.stages.get(ind - 1));
	}

	//@return true if the stage was not cleared before
	public boolean markCleared(StoryChapter c, StoryStage s) {
		return save.setCleared(c.id, s.id);
	}
}
