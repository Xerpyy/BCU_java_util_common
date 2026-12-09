package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;
import common.pack.Identifier;
import common.util.unit.AbEnemy;
import common.util.unit.Enemy;
import common.util.unit.Form;
import common.util.unit.Unit;


//map decorations. Place a unit/enemy animation on the map! very flexible!
@JsonClass
public class StoryDecoration {

	public static final int MIN_SCALE = 5, MAX_SCALE = 1000;
	@JsonField
	public Identifier<Unit> unit;
	@JsonField
	public int form = 0;
	@JsonField
	public Identifier<AbEnemy> enemy;

	@JsonField
	public int x = 0, y = 0;
	@JsonField
	public boolean flip = false;
	@JsonField
	public int scale = 100;

	@JsonClass.JCConstructor
	public StoryDecoration() {
	}

	public StoryDecoration(Form f, int x, int y) {
		unit = f.uid;
		form = f.fid;
		this.x = x;
		this.y = y;
	}

	public StoryDecoration(Enemy e, int x, int y) {
		enemy = e.id;
		this.x = x;
		this.y = y;
	}

	public boolean isUnit() {
		return unit != null;
	}

	//@return the form, null if it is an enemy or the unit does not exist anymore
	public Form getForm() {
		if (unit == null)
			return null;
		try {
			Unit u = unit.get();
			if (u == null || u.forms == null || u.forms.length == 0)
				return null;
			return u.forms[Math.max(0, Math.min(form, u.forms.length - 1))];
		} catch (Exception e) {
			return null;
		}
	}

	//@return the enemy, null if it is a unit or the enemy does not exist anymore
	public Enemy getEnemy() {
		if (enemy == null)
			return null;
		try {
			AbEnemy e = enemy.get();
			return e instanceof Enemy ? (Enemy) e : null;
		} catch (Exception e) {
			return null;
		}
	}
	public static int clampScale(int s) {
		return Math.max(MIN_SCALE, Math.min(MAX_SCALE, s));
	}
}
