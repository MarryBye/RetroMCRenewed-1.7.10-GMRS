package com.marrybye.retromcrenewed.modules.hud.client;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;

import org.apache.logging.log4j.Level;

import cpw.mods.fml.common.FMLLog;

/** Puts a screenshot into the clipboard, for chats and pictures. */
public final class ScreenshotClipboard {

    private ScreenshotClipboard() {}

    static final class Picture implements Transferable {

        private final BufferedImage image;

        Picture(BufferedImage image) {
            this.image = image;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[] { DataFlavor.imageFlavor };
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!this.isDataFlavorSupported(flavor)) throw new UnsupportedFlavorException(flavor);
            return this.image;
        }
    }

    /** In a thread of its own, since the system converts the whole picture. */
    public static void copy(BufferedImage image) {
        if (!HudConfig.copyScreenshots) return;
        Thread thread = new Thread(() -> {
            try {
                Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new Picture(image), null);
            } catch (RuntimeException | Error e) {
                FMLLog.log(Level.WARN, e, "The screenshot could not be copied to the clipboard");
            }
        }, "Screenshot clipboard");
        thread.setDaemon(true);
        thread.start();
    }
}
