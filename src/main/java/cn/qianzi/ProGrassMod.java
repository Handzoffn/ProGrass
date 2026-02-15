package cn.qianzi;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import java.util.AbstractMap;

import cn.qianzi.client.ConfigScreen;

@Mod("prograss")
public class ProGrassMod {
        public static final Logger LOGGER = LogManager.getLogger(ProGrassMod.class);
        public static final String MODID = "prograss";

        public ProGrassMod() {
                if (FMLLoader.getDist() != Dist.DEDICATED_SERVER) {
                        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                                () -> new ConfigScreenHandler.ConfigScreenFactory(ConfigScreen::create));
                }
                
                MinecraftForge.EVENT_BUS.register(this);
                
                // 注册模块
                MinecraftForge.EVENT_BUS.register(new cn.qianzi.modules.AimbotModule());
                MinecraftForge.EVENT_BUS.register(new cn.qianzi.modules.GuidedBulletModule());
                MinecraftForge.EVENT_BUS.register(new cn.qianzi.modules.AutoFireModule());
                
                // AntiAim - 已禁用
                // MinecraftForge.EVENT_BUS.register(new cn.qianzi.server.ServerEventHandler());
        }

        public static <T> void addNetworkMessage(Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer) {
                // 网络包注册 - 已禁用
        }

        private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

        public static void queueServerWork(int tick, Runnable action) {
                if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
                        workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
        }

        @SubscribeEvent
        public void tick(TickEvent.ServerTickEvent event) {
                if (event.phase == TickEvent.Phase.END) {
                        List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
                        workQueue.forEach(work -> {
                                work.setValue(work.getValue() - 1);
                                if (work.getValue() == 0)
                                        actions.add(work);
                        });
                        actions.forEach(e -> e.getKey().run());
                        workQueue.removeAll(actions);
                }
        }
}
