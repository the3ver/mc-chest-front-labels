package net.frank.chestfrontlabels.gametest;

import java.util.Objects;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.frank.chestfrontlabels.ChestLabels;
import net.frank.chestfrontlabels.client.ChestLabelScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

// Einzel- und Doppeltruhe mit Beschriftung, Screenshot von vorn
public class ChestLabelClientGameTest implements FabricClientGameTest {

    private static final BlockPos SINGLE = new BlockPos(0, 100, 0);
    // Blick nach Süden: die linke Hälfte hat ihre rechte im Uhrzeigersinn, also im Westen
    private static final BlockPos DOUBLE_LEFT = new BlockPos(3, 100, 0);
    private static final BlockPos DOUBLE_RIGHT = new BlockPos(2, 100, 0);
    // Länger als eine Zeile, der Editor bricht sie selbst um
    private static final String WRAPPED = "Erze Kohle Gold Eisen Kupfer";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runCommand("time set noon");
            game.getServer().runCommand("weather clear");
            game.getServer().runCommand("fill -3 99 -3 6 104 6 air");
            game.getServer().runCommand("fill -3 99 -3 6 99 6 stone");
            game.getServer().runCommand("setblock 0 100 0 chest[facing=south]");
            game.getServer().runCommand("setblock 2 100 0 chest[facing=south,type=right]");
            game.getServer().runCommand("setblock 3 100 0 chest[facing=south,type=left]");
            game.getServer().runCommand("tp @p 2.0 100 2.8 180 30");
            context.runOnClient(client -> {
                //? if >=26.1 {
                if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
                //?} else {
                /*client.options.hideGui = true;
                 *///?}
            });
            //? if >=26.1 {
            game.getConnection().waitForChunksRender();
            //?} else {
            /*game.getClientWorld().waitForChunksRender();
             *///?}
            // Erst beschriften, wenn der Client die Truhen kennt, sonst kommt die Änderung vor dem Block an
            game.getServer().runOnServer(server -> {
                label(server.overworld(), SINGLE, "Erze\nKohle");
                label(server.overworld(), DOUBLE_LEFT, "Holz, Stein und Glas");
                label(server.overworld(), DOUBLE_RIGHT, "Holz, Stein und Glas");
            });
            context.waitTicks(20);

            assertLabelOnClient(context, "Erze\nKohle");

            context.takeScreenshot(TestScreenshotOptions.of("chest-labels").withSize(1920, 1080));

            context.setScreen(() -> new ChestLabelScreen(SINGLE, "Erze\nKohle"));
            context.takeScreenshot("editor");

            // Truhe normal öffnen, dann über den Knopf in der Truhenansicht zum Editor
            context.setScreen(() -> null);
            game.getServer().runCommand("tp @p 0.5 100 2.5 180 31");
            context.waitTicks(5);
            context.getInput().pressKey(options -> options.keyUse);
            context.waitForScreen(ContainerScreen.class);
            context.takeScreenshot("chest-screen");
            context.clickScreenButton("screen.chest-front-labels.button");
            context.waitForScreen(ChestLabelScreen.class);

            // Lange Zeile ohne Enter eintippen und bestätigen: gespeichert wird, was im Editor steht
            context.setScreen(() -> new ChestLabelScreen(SINGLE, ""));
            context.getInput().typeChars(WRAPPED);
            context.takeScreenshot("editor-wrapped");
            context.clickScreenButton("gui.done");
            context.waitTicks(20);
            context.takeScreenshot("chest-wrapped");
            assertLabelOnClient(context, WRAPPED);
        }
    }

    private static void assertLabelOnClient(ClientGameTestContext context, String expected) {
        String synced = context.computeOnClient(
                client -> Objects.requireNonNull(client.level).getBlockEntity(SINGLE) instanceof ChestBlockEntity chest
                        ? ChestLabels.labelOf(chest)
                        : "");
        if (!synced.equals(expected))
            throw new AssertionError("Beschriftung am Client: '" + synced + "', erwartet '" + expected + "'");
    }

    private static void label(Level level, BlockPos pos, String text) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest))
            throw new AssertionError("Keine Truhe: " + pos);
        chest.setAttached(ChestLabels.LABEL, text);
        chest.setChanged();
    }
}
