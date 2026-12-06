package core;

import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.Pathfinder;
import mindustry.entities.units.AIController;
import mindustry.gen.Building;
import mindustry.type.Weapon;
import mindustry.world.Tile;

public class TdAI extends AIController {
    public static final float ENGAGE_DISTANCE = 10f * Vars.tilesize;
    @Override
    public boolean keepState() {
        return true;
    }
    @Override
    public boolean isLogicControllable() {
        return false;
    }
    @Override
    public void updateMovement() {
        Building core = getTargetCore();
        if (core == null) return;
        if (unit.isFlying()) {
            moveTo(core, 0f, 30f);
        } else {
            float touchRadius = core.block.size * Vars.tilesize / 2f + unit.hitSize / 2f;
            if (!unit.within(core, touchRadius)) {
                Tile tile = unit.tileOn();
                Tile next = null;
                if (tile != null) {
                    var field = Vars.pathfinder.getField(unit.team, Pathfinder.costGround, Pathfinder.fieldCore);
                    next = Vars.pathfinder.getTargetTile(tile, field);
                }
                if (next != null && next != tile) {
                    Tmp.v2.set(next.worldx() + Vars.tilesize / 2f, next.worldy() + Vars.tilesize / 2f);
                    moveTo(Tmp.v2, 0f, 20f);
                } else {
                    moveTo(core, 0f, 30f);
                }
            }
        }
        if (!unit.type.omniMovement) {
            unit.lookAt(unit.prefRotation());
        }
    }
    @Override
    public void updateWeapons() {
        Building core = getTargetCore();
        boolean inRange = core != null && unit.within(core, ENGAGE_DISTANCE);
        unit.isShooting = inRange;
        if (inRange) {
            target = core;
            for (var mount : unit.mounts) {
                Weapon weapon = mount.weapon;
                if (!weapon.controllable || weapon.noAttack) continue;
                mount.target = core;
                mount.aimX = core.x;
                mount.aimY = core.y;
                mount.shoot = true;
                mount.rotate = true;
            }
            faceTarget();
        } else {
            target = null;
            for (var mount : unit.mounts) {
                mount.target = null;
                mount.shoot = false;
            }
        }
    }
    public Building getTargetCore() {
        Building core = unit != null ? unit.closestEnemyCore() : null;
        if (core != null && core.isValid()) return core;
        if (!WaveSpawner.cores.isEmpty()) {
            var fallback = WaveSpawner.cores.first();
            if (fallback != null && fallback.isValid()) return fallback;
        }
        return null;
    }
}
