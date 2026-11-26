package com.moonwatch.slendytubbies.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.moonwatch.slendytubbies.story.StoryManager;
import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.sanity.SanityHelper;
import com.moonwatch.slendytubbies.sanity.SanityManager;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /moonwatch sanity set <0-100> | /moonwatch screamer test  | /moonwatch story set <0-5> | reset | complete | status */
@EventBusSubscriber(modid = SlendyTubbies.MODID)
public class MoonWatchCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("moonwatch")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("sanity")
                        .then(Commands.literal("set")
                                .then(Commands.argument("value", FloatArgumentType.floatArg(0, 100))
                                        .executes(ctx -> {
                                            var p = ctx.getSource().getPlayerOrException();
                                            float v = FloatArgumentType.getFloat(ctx, "value");
                                            SanityHelper.set(p, v);
                                            ctx.getSource().sendSuccess(() ->
                                                    Component.translatable("slendytubbies.sanity.set", v), false);
                                            return 1;
                                        }))))
                .then(Commands.literal("story")
                        .then(Commands.literal("set").then(Commands.argument("act", IntegerArgumentType.integer(0, 5))
                                .executes(ctx -> {
                                    var p = ctx.getSource().getPlayerOrException();
                                    int a = IntegerArgumentType.getInteger(ctx, "act");
                                    if (a == 0) StoryManager.reset(p); else StoryManager.enterAct(p, a);
                                    return 1;
                                })))
                        .then(Commands.literal("reset").executes(ctx -> { StoryManager.reset(ctx.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("complete").executes(ctx -> { StoryManager.complete(ctx.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("status").executes(ctx -> {
                            var p = ctx.getSource().getPlayerOrException();
                            ctx.getSource().sendSuccess(() -> StoryManager.statusText(p), false);
                            return 1;
                        })))
                .then(Commands.literal("infect").executes(ctx -> {
                    var p = ctx.getSource().getPlayerOrException();
                    var near = p.level().getEntitiesOfClass(com.moonwatch.slendytubbies.entity.TubbyEntity.class, p.getBoundingBox().inflate(10),
                            t -> !t.isFighter() && !t.isTransforming());
                    near.stream().min(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(p))).ifPresent(com.moonwatch.slendytubbies.entity.TubbyEntity::infect);
                    return near.isEmpty() ? 0 : 1;
                }))
                .then(Commands.literal("screamer")
                        .then(Commands.literal("test").executes(ctx -> {
                            SanityManager.forceScreamer(ctx.getSource().getPlayerOrException());
                            ctx.getSource().sendSuccess(() ->
                                    Component.translatable("slendytubbies.screamer.sent"), false);
                            return 1;
                        }))));
    }
}
