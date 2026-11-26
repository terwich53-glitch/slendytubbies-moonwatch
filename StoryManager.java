package com.moonwatch.slendytubbies.story;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.entity.SlendyEntity;
import com.moonwatch.slendytubbies.dialogue.DialogueManager;
import com.moonwatch.slendytubbies.registry.ModAttachments;
import com.moonwatch.slendytubbies.registry.ModBlocks;
import com.moonwatch.slendytubbies.registry.ModEntities;
import com.moonwatch.slendytubbies.registry.ModItems;
import com.moonwatch.slendytubbies.sanity.SanityHelper;
import com.moonwatch.slendytubbies.sanity.SanityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Modo Historia "MoonWatch": 4 actos + final. Estado persistente en StoryData. */
@EventBusSubscriber(modid = SlendyTubbies.MODID)
public class StoryManager {
    private static final int F_NIGHT = 1, F_BOSS = 4;
    private static final Map<UUID, Set<Long>> CAMERAS = new HashMap<>();
    private static final Map<UUID, Long> NEXT_WAVE = new HashMap<>();

    public static StoryData get(Player p) { return p.getData(ModAttachments.STORY); }
    public static void set(ServerPlayer p, StoryData d) { p.setData(ModAttachments.STORY, d); }
    private static void say(ServerPlayer sp, String key, Object... args) { sp.sendSystemMessage(Component.translatable(key, args)); }

    // ------------------------------------------------------------ eventos
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp && get(sp).act() == 0) enterAct(sp, 1);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0) return;
        StoryData d = get(sp);
        switch (d.act()) {
            case 1 -> act1(sp, d);
            case 2 -> { if (d.notes() >= 5 && d.cameras() >= 3 && count(sp, ModItems.INFECTED_CUSTARD.get()) >= 3) enterAct(sp, 3); }
            case 3 -> act3(sp, d);
            default -> {}
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer sp)) return;
        LivingEntity v = e.getEntity();
        if (!v.getType().is(SanityManager.SLENDYTUBBIES)) return;
        StoryData d = get(sp);
        if (d.act() == 4 && v.getType() == ModEntities.SLENDY_PO.get()) { finish(sp); return; }
        set(sp, d.withKills(d.kills() + 1));
        progress(sp);
    }

    // ------------------------------------------------------------ actos
    private static void act1(ServerPlayer sp, StoryData d) {
        ServerLevel lvl = sp.serverLevel();
        boolean night = lvl.getDayTime() % 24000L > 13000L;
        boolean far = sp.blockPosition().distSqr(lvl.getSharedSpawnPos()) > 100.0 * 100.0;
        if ((d.flags() & F_NIGHT) == 0 && (night || far) && sp.tickCount > 200) {
            set(sp, d.withFlags(d.flags() | F_NIGHT));
            spawnNear(sp, ModEntities.SLENDY_TINKY.get(), 18);
            say(sp, "slendytubbies.story.infection");
            d = get(sp);
        }
        if (d.tamed() >= 1 && d.kills() >= 1) enterAct(sp, 2);
    }

    private static void act3(ServerPlayer sp, StoryData d) {
        ServerLevel lvl = sp.serverLevel();
        long now = lvl.getGameTime();
        if (now >= NEXT_WAVE.getOrDefault(sp.getUUID(), 0L)) {
            NEXT_WAVE.put(sp.getUUID(), now + 800L);
            int near = lvl.getEntitiesOfClass(SlendyEntity.class, sp.getBoundingBox().inflate(48)).size();
            if (near < 4) {
                var types = List.of(ModEntities.SLENDY_TINKY, ModEntities.SLENDY_DIPSY, ModEntities.SLENDY_LAA_LAA);
                spawnNear(sp, types.get(sp.getRandom().nextInt(types.size())).get(), 24);
                say(sp, "slendytubbies.story.wave");
            }
        }
        if (d.kills() >= 8) enterAct(sp, 4);
    }

    public static void enterAct(ServerPlayer sp, int act) {
        StoryData d = get(sp);
        set(sp, new StoryData(act, d.notes(), d.cameras(), d.tamed(), 0, 0));
        ServerLevel lvl = sp.serverLevel();
        switch (act) {
            case 1 -> {
                BlockPos c = sp.blockPosition().offset(6, 0, 0);
                buildCamp(lvl, c);
                say(sp, "slendytubbies.story.act1", c.getX(), c.getZ());
            }
            case 2 -> {
                BlockPos t = target(sp, 60);
                buildFacility(lvl, t);
                say(sp, "slendytubbies.story.act2", t.getX(), t.getZ());
            }
            case 3 -> {
                say(sp, "slendytubbies.story.act3");
                // la infeccion se extiende: hasta 2 Tubbies salvajes cercanos se transforman
                var wild = lvl.getEntitiesOfClass(com.moonwatch.slendytubbies.entity.TubbyEntity.class, sp.getBoundingBox().inflate(48),
                        t -> !t.isTame() && !t.isFighter());
                for (int i = 0; i < Math.min(2, wild.size()); i++) wild.get(i).infect();
            }
            case 4 -> {
                BlockPos t = target(sp, 40);
                buildDome(lvl, t);
                set(sp, get(sp).withFlags(F_BOSS));
                say(sp, "slendytubbies.story.act4", t.getX(), t.getZ());
            }
            case 5 -> finish(sp);
            default -> {}
        }
        if (act >= 1 && act <= 4) DialogueManager.playVoice(sp, "announcer.act" + act);
    }

    public static void finish(ServerPlayer sp) {
        StoryData d = get(sp);
        set(sp, new StoryData(5, d.notes(), d.cameras(), d.tamed(), d.kills(), d.flags()));
        var enchants = sp.serverLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack saw = new ItemStack(ModItems.CHAINSAW.get());
        saw.enchant(enchants.getOrThrow(Enchantments.SHARPNESS), 5);
        saw.enchant(enchants.getOrThrow(Enchantments.UNBREAKING), 3);
        ItemStack hat = new ItemStack(ModItems.DIPSY_HAT.get());
        hat.set(DataComponents.CUSTOM_NAME, Component.translatable("slendytubbies.story.gilded_hat"));
        hat.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
        sp.getInventory().placeItemBackInInventory(saw);
        sp.getInventory().placeItemBackInInventory(hat);
        SanityHelper.set(sp, 100f);
        say(sp, "slendytubbies.story.act5");
        DialogueManager.playVoice(sp, "announcer.act5");
    }

    public static void reset(ServerPlayer sp) {
        set(sp, StoryData.DEFAULT);
        CAMERAS.remove(sp.getUUID());
        say(sp, "slendytubbies.story.reset");
    }

    public static void complete(ServerPlayer sp) {
        int a = get(sp).act();
        if (a < 5) enterAct(sp, a + 1);
    }

    // ------------------------------------------------------------ hooks
    public static void onTame(ServerPlayer sp) {
        StoryData d = get(sp);
        set(sp, d.withTamed(d.tamed() + 1));
        progress(sp);
    }

    public static void onCameraUsed(ServerPlayer sp, BlockPos pos) {
        StoryData d = get(sp);
        if (d.act() >= 2 && CAMERAS.computeIfAbsent(sp.getUUID(), k -> new HashSet<>()).add(pos.asLong())) {
            set(sp, d.withCameras(d.cameras() + 1));
            progress(sp);
        }
    }

    /** @return true si leyo una nota nueva (se consume el item). */
    public static boolean readNote(ServerPlayer sp) {
        StoryData d = get(sp);
        if (d.notes() >= 5) { say(sp, "slendytubbies.note.done"); return false; }
        int n = d.notes() + 1;
        set(sp, d.withNotes(n));
        say(sp, "slendytubbies.note." + n);
        progress(sp);
        return true;
    }

    public static void announce(ServerPlayer sp) { say(sp, "slendytubbies.announcer." + get(sp).act()); }

    public static void progress(ServerPlayer sp) { sp.displayClientMessage(statusText(sp), true); }

    public static Component statusText(ServerPlayer sp) {
        StoryData d = get(sp);
        return Component.translatable("slendytubbies.story.status", d.act(), d.notes(), d.cameras(),
                count(sp, ModItems.INFECTED_CUSTARD.get()), d.tamed(), d.kills());
    }

    // ------------------------------------------------------------ utilidades y construccion
    private static int count(ServerPlayer sp, Item item) {
        int n = 0;
        for (ItemStack s : sp.getInventory().items) if (s.is(item)) n += s.getCount();
        return n;
    }

    private static <T extends Mob> T spawnNear(ServerPlayer sp, EntityType<T> type, double dist) {
        ServerLevel lvl = sp.serverLevel();
        double a = sp.getRandom().nextDouble() * Math.PI * 2;
        int x = Mth.floor(sp.getX() + Math.cos(a) * dist), z = Mth.floor(sp.getZ() + Math.sin(a) * dist);
        int y = lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return type.spawn(lvl, new BlockPos(x, y, z), MobSpawnType.EVENT);
    }

    private static BlockPos target(ServerPlayer sp, double dist) {
        double a = sp.getRandom().nextDouble() * Math.PI * 2;
        return new BlockPos(Mth.floor(sp.getX() + Math.cos(a) * dist), 0, Mth.floor(sp.getZ() + Math.sin(a) * dist));
    }

    private static BlockPos surface(ServerLevel lvl, BlockPos c) {
        return new BlockPos(c.getX(), lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.getX(), c.getZ()), c.getZ());
    }

    private static void put(ServerLevel l, BlockPos p, net.minecraft.world.level.block.Block b) { l.setBlock(p, b.defaultBlockState(), 3); }

    private static void buildCamp(ServerLevel lvl, BlockPos c) {
        BlockPos o = surface(lvl, c);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            put(lvl, o.offset(dx, -1, dz), Blocks.SPRUCE_PLANKS);
            for (int dy = 0; dy <= 3; dy++) put(lvl, o.offset(dx, dy, dz), Blocks.AIR);
        }
        for (int sx : new int[]{-4, 4}) for (int sz : new int[]{-4, 4}) {
            put(lvl, o.offset(sx, 0, sz), Blocks.SPRUCE_FENCE);
            put(lvl, o.offset(sx, 1, sz), Blocks.TORCH);
        }
        put(lvl, o, Blocks.CAMPFIRE);
        put(lvl, o.offset(3, 0, 0), ModBlocks.ANNOUNCER_BLOCK.get());
        put(lvl, o.offset(-3, 0, 0), ModBlocks.CUSTARD_MACHINE.get());
        put(lvl, o.offset(0, 0, 3), ModBlocks.SECURITY_CAMERA.get());
        ModEntities.TINKY_WINKY.get().spawn(lvl, o.offset(2, 0, 2), MobSpawnType.EVENT);
        ModEntities.DIPSY.get().spawn(lvl, o.offset(-2, 0, 2), MobSpawnType.EVENT);
    }

    private static void buildFacility(ServerLevel lvl, BlockPos c) {
        BlockPos o = surface(lvl, c);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) for (int dy = -1; dy <= 4; dy++) {
            boolean shell = dy == -1 || dy == 4 || Math.abs(dx) == 4 || Math.abs(dz) == 4;
            boolean door = dz == 4 && dx == 0 && (dy == 0 || dy == 1);
            put(lvl, o.offset(dx, dy, dz), shell && !door ? Blocks.STONE_BRICKS : Blocks.AIR);
        }
        put(lvl, o.offset(-3, 0, -3), ModBlocks.SECURITY_CAMERA.get());
        put(lvl, o.offset(3, 0, -3), ModBlocks.SECURITY_CAMERA.get());
        BlockPos chest = o.offset(0, 0, -3);
        put(lvl, chest, Blocks.CHEST);
        if (lvl.getBlockEntity(chest) instanceof ChestBlockEntity cb) {
            cb.setItem(0, new ItemStack(ModItems.STORY_NOTE.get(), 5));
            cb.setItem(1, new ItemStack(ModItems.INFECTED_CUSTARD.get(), 3));
        }
    }

    private static void buildDome(ServerLevel lvl, BlockPos c) {
        BlockPos o = surface(lvl, c);
        for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {
            if (dx * dx + dz * dz > 81) continue;
            put(lvl, o.offset(dx, -1, dz), Blocks.POLISHED_BLACKSTONE_BRICKS);
            for (int dy = 0; dy <= 5; dy++) put(lvl, o.offset(dx, dy, dz), Blocks.AIR);
        }
        for (int sx : new int[]{-6, 6}) for (int sz : new int[]{-6, 6}) {
            for (int dy = 0; dy <= 3; dy++) put(lvl, o.offset(sx, dy, sz), Blocks.POLISHED_BLACKSTONE_BRICKS);
            put(lvl, o.offset(sx, 4, sz), Blocks.SOUL_TORCH);
        }
        SlendyEntity po = ModEntities.SLENDY_PO.get().spawn(lvl, o.above(), MobSpawnType.EVENT);
        if (po != null) po.setPersistenceRequired();
    }
}
