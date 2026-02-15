package cn.qianzi.client;

import net.minecraftforge.client.gui.widget.ForgeSlider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import cn.qianzi.config.ModuleConfig;
import cn.qianzi.modules.AntiAimModule;
import java.util.ArrayList;
import java.util.List;

public class VanillaConfigScreen extends Screen {
    private final Screen parent;
    private ConfigListWidget list;

    protected VanillaConfigScreen(Screen parent) {
        super(Component.literal("ProGrass Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModuleConfig.syncFromModules();
        
        this.list = new ConfigListWidget(this.minecraft, this.width, this.height - 60, 30, this.height - 30);
        
        // ========== ESP 区域 ==========
        this.list.addHeader("§e[ ESP 配置 ]");
        this.list.addRow()
            .addToggle("启用ESP", () -> ModuleConfig.espEnabled, val -> {
                ModuleConfig.espEnabled = val;
                ModuleConfig.syncToModules();
            })
            .addSlider("ESP范围: ", 10, 500, ModuleConfig.espRange, 1, 0, val -> ModuleConfig.espRange = val);
        this.list.addRow()
            .addToggle("显示非玩家", () -> ModuleConfig.espShowNonPlayer, val -> ModuleConfig.espShowNonPlayer = val)
            .addToggle("显示可见性", () -> ModuleConfig.espShowVisibility, val -> ModuleConfig.espShowVisibility = val);
        
        // ========== Aimbot 区域 ==========
        this.list.addHeader("§e[ 自瞄 配置 ]");
        this.list.addRow()
            .addToggle("启用自瞄", () -> ModuleConfig.aimbotEnabled, val -> {
                ModuleConfig.aimbotEnabled = val;
                ModuleConfig.syncToModules();
            })
            .addSlider("目标范围: ", 10, 200, ModuleConfig.aimbotRange, 1, 0, val -> {
                ModuleConfig.aimbotRange = val;
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("FOV半径: ", 10, 180, ModuleConfig.aimbotFovRadius, 1, 0, val -> {
                ModuleConfig.aimbotFovRadius = val.floatValue();
                ModuleConfig.syncToModules();
            })
            .addSlider("平滑速度: ", 1, 50, ModuleConfig.aimbotSmoothFactor, 0.1, 1, val -> {
                ModuleConfig.aimbotSmoothFactor = val.floatValue();
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("跟枪速度: ", 0.5, 5, ModuleConfig.aimbotTrackingSpeed, 0.1, 1, val -> {
                ModuleConfig.aimbotTrackingSpeed = val.floatValue();
                ModuleConfig.syncToModules();
            })
            .addSlider("锁定强度: ", 0.1, 1.0, ModuleConfig.aimbotLockStrength, 0.1, 1, val -> {
                ModuleConfig.aimbotLockStrength = val.floatValue();
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("锁定灵敏度: ", 1, 50, ModuleConfig.cameraMoveThreshold, 1, 0, val -> ModuleConfig.cameraMoveThreshold = val.floatValue())
            .addCycle("瞄准点", ModuleConfig.AIM_POINT_NAMES, () -> ModuleConfig.aimbotAimPoint, val -> {
                ModuleConfig.aimbotAimPoint = val;
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addToggle("显示FOV圆圈", () -> ModuleConfig.aimbotShowFovCircle, val -> {
                ModuleConfig.aimbotShowFovCircle = val;
                ModuleConfig.syncToModules();
            })
            .addToggle("隔墙自瞄", () -> ModuleConfig.aimbotWallAim, val -> {
                ModuleConfig.aimbotWallAim = val;
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addToggle("视线检测", () -> ModuleConfig.aimbotCheckLineOfSight, val -> {
                ModuleConfig.aimbotCheckLineOfSight = val;
                ModuleConfig.syncToModules();
            })
            .addToggle("需要右键瞄准", () -> ModuleConfig.aimbotRequireRightClick, val -> ModuleConfig.aimbotRequireRightClick = val);
        
        // ========== AutoFire 区域 ==========
        this.list.addHeader("§e[ 自动开火 配置 ]");
        this.list.addRow()
            .addToggle("启用自动开火", () -> ModuleConfig.autoFireEnabled, val -> {
                ModuleConfig.autoFireEnabled = val;
                ModuleConfig.syncToModules();
            })
            .addCycle("开火模式", ModuleConfig.AUTOFIRE_MODE_NAMES, () -> ModuleConfig.autoFireMode, val -> {
                ModuleConfig.autoFireMode = val;
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("触发范围: ", 10, 200, ModuleConfig.autoFireRange, 1, 0, val -> {
                ModuleConfig.autoFireRange = val;
                ModuleConfig.syncToModules();
            })
            .addSlider("开火间隔(ms): ", 50, 1000, ModuleConfig.autoFireInterval, 10, 0, val -> {
                ModuleConfig.autoFireInterval = val.intValue();
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("触发FOV: ", 1, 30, ModuleConfig.autoFireFov, 0.5, 1, val -> {
                ModuleConfig.autoFireFov = val.floatValue();
                ModuleConfig.syncToModules();
            })
            .addSlider("连发数量: ", 1, 10, ModuleConfig.autoFireBurstCount, 1, 0, val -> {
                ModuleConfig.autoFireBurstCount = val.intValue();
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addToggle("隔墙开火", () -> ModuleConfig.autoFireWallFire, val -> {
                ModuleConfig.autoFireWallFire = val;
                ModuleConfig.syncToModules();
            })
            .addToggle("视线检测", () -> ModuleConfig.autoFireCheckLOS, val -> {
                ModuleConfig.autoFireCheckLOS = val;
                ModuleConfig.syncToModules();
            });
        
        this.list.addHeader("§e[ 反自瞄 配置 ]");
        this.list.addRow()
            .addToggle("启用反自瞄", () -> ModuleConfig.antiAimEnabled, val -> {
                ModuleConfig.antiAimEnabled = val;
                ModuleConfig.syncToModules();
            })
            .addToggle("无敌模式", () -> ModuleConfig.antiAimInvincible, val -> {
                ModuleConfig.antiAimInvincible = val;
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addCycle("模式", AntiAimModule.MODE_NAMES, () -> ModuleConfig.antiAimMode, val -> {
                ModuleConfig.antiAimMode = val;
                ModuleConfig.syncToModules();
            })
            .addSlider("偏航偏移: ", 0, 360, ModuleConfig.antiAimYawOffset, 1, 0, val -> {
                ModuleConfig.antiAimYawOffset = val.floatValue();
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("俯仰角: ", -90, 90, ModuleConfig.antiAimPitch, 1, 0, val -> {
                ModuleConfig.antiAimPitch = val.floatValue();
                ModuleConfig.syncToModules();
            })
            .addSlider("旋转速度: ", 0, 60, ModuleConfig.antiAimSpinSpeed, 1, 0, val -> {
                ModuleConfig.antiAimSpinSpeed = val.floatValue();
                ModuleConfig.syncToModules();
            });
        
        this.list.addRow()
            .addSlider("抖动幅度: ", 0, 360, ModuleConfig.antiAimJitter, 1, 0, val -> {
                ModuleConfig.antiAimJitter = val.floatValue();
                ModuleConfig.syncToModules();
            });
        
        this.addWidget(this.list);
        
        // 完成按钮
        this.addRenderableWidget(Button.builder(Component.literal("§e完成"), b -> {
            ModuleConfig.syncToModules();
            this.minecraft.setScreen(parent);
        }).bounds(this.width / 2 - 100, this.height - 25, 200, 20).build());
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, "§6§lProGrass Configuration", this.width / 2, 12, 0xFFFFFF);
        this.list.render(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    
    @Override
    public void onClose() {
        ModuleConfig.syncToModules();
        this.minecraft.setScreen(parent);
    }
    
    // 自定义滚动列表组件
    class ConfigListWidget extends ContainerObjectSelectionList<ConfigListWidget.Entry> {
        
        public ConfigListWidget(Minecraft mc, int width, int height, int y0, int y1) {
            super(mc, width, height, y0, y1, 24);
        }
        
        public void addHeader(String text) {
            this.addEntry(new HeaderEntry(text));
        }
        
        public RowBuilder addRow() {
            RowEntry row = new RowEntry();
            this.addEntry(row);
            return new RowBuilder(row);
        }
        
        @Override
        public int getRowWidth() {
            return this.width - 25;
        }
        
        @Override
        protected int getScrollbarPosition() {
            return this.width - 8;
        }
        
        class RowBuilder {
            private final RowEntry row;
            
            RowBuilder(RowEntry row) {
                this.row = row;
            }
            
            public RowBuilder addSlider(String label, double min, double max, double current, double step, int precision, java.util.function.Consumer<Double> onChange) {
                row.addWidget(new SliderWidget(label, min, max, current, step, precision, onChange));
                return this;
            }
            
            public RowBuilder addToggle(String label, java.util.function.Supplier<Boolean> getter, java.util.function.Consumer<Boolean> setter) {
                row.addWidget(new ToggleWidget(label, getter, setter));
                return this;
            }
            
            public RowBuilder addCycle(String label, String[] options, java.util.function.Supplier<Integer> getter, java.util.function.Consumer<Integer> setter) {
                row.addWidget(new CycleWidget(label, options, getter, setter));
                return this;
            }
        }
        
        abstract class Entry extends ContainerObjectSelectionList.Entry<Entry> {}
        
        class HeaderEntry extends Entry {
            private final String text;
            
            HeaderEntry(String text) {
                this.text = text;
            }
            
            @Override
            public void render(net.minecraft.client.gui.GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
                graphics.drawCenteredString(Minecraft.getInstance().font, text, left + width / 2, top + 5, 0xFFFFFF);
            }
            
            @Override
            public List<? extends GuiEventListener> children() { return new ArrayList<>(); }
            
            @Override
            public List<? extends NarratableEntry> narratables() { return new ArrayList<>(); }
        }
        
        class RowEntry extends Entry {
            private final List<WidgetWrapper> widgets = new ArrayList<>();
            
            void addWidget(WidgetWrapper widget) {
                widgets.add(widget);
            }
            
            @Override
            public void render(net.minecraft.client.gui.GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
                int count = widgets.size();
                if (count == 0) return;
                
                int gap = 5;
                int widgetWidth = (width - (count - 1) * gap) / count;
                
                for (int i = 0; i < count; i++) {
                    int x = left + i * (widgetWidth + gap);
                    widgets.get(i).render(graphics, x, top, widgetWidth, 20, mouseX, mouseY, partialTick);
                }
            }
            
            @Override
            public List<? extends GuiEventListener> children() {
                List<GuiEventListener> list = new ArrayList<>();
                for (WidgetWrapper w : widgets) {
                    list.addAll(w.getChildren());
                }
                return list;
            }
            
            @Override
            public List<? extends NarratableEntry> narratables() {
                List<NarratableEntry> list = new ArrayList<>();
                for (WidgetWrapper w : widgets) {
                    list.addAll(w.getNarratables());
                }
                return list;
            }
        }
        
        abstract class WidgetWrapper {
            abstract void render(net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int width, int height, int mouseX, int mouseY, float partialTick);
            abstract List<? extends GuiEventListener> getChildren();
            abstract List<? extends NarratableEntry> getNarratables();
        }
        
        class SliderWidget extends WidgetWrapper {
            private final ForgeSlider slider;
            private final java.util.function.Consumer<Double> onChange;
            
            SliderWidget(String label, double min, double max, double current, double step, int precision, java.util.function.Consumer<Double> onChange) {
                this.onChange = onChange;
                this.slider = new ForgeSlider(0, 0, 100, 20, 
                    Component.literal(label), Component.empty(), min, max, current, step, precision, true);
            }
            
            @Override
            void render(net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int width, int height, int mouseX, int mouseY, float partialTick) {
                slider.setX(x);
                slider.setY(y);
                slider.setWidth(width);
                slider.render(graphics, mouseX, mouseY, partialTick);
                if (onChange != null) {
                    onChange.accept(slider.getValue());
                }
            }
            
            @Override
            List<? extends GuiEventListener> getChildren() { return List.of(slider); }
            
            @Override
            List<? extends NarratableEntry> getNarratables() { return List.of(slider); }
        }
        
        class ToggleWidget extends WidgetWrapper {
            private final Button button;
            private final java.util.function.Supplier<Boolean> getter;
            private final java.util.function.Consumer<Boolean> setter;
            private final String label;
            
            ToggleWidget(String label, java.util.function.Supplier<Boolean> getter, java.util.function.Consumer<Boolean> setter) {
                this.label = label;
                this.getter = getter;
                this.setter = setter;
                this.button = Button.builder(Component.empty(), b -> {
                    setter.accept(!getter.get());
                }).bounds(0, 0, 100, 20).build();
            }
            
            @Override
            void render(net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int width, int height, int mouseX, int mouseY, float partialTick) {
                button.setX(x);
                button.setY(y);
                button.setWidth(width);
                button.setMessage(Component.literal(label + ": " + (getter.get() ? "§a开" : "§c关")));
                button.render(graphics, mouseX, mouseY, partialTick);
            }
            
            @Override
            List<? extends GuiEventListener> getChildren() { return List.of(button); }
            
            @Override
            List<? extends NarratableEntry> getNarratables() { return List.of(button); }
        }
        
        class CycleWidget extends WidgetWrapper {
            private final Button button;
            private final String[] options;
            private final java.util.function.Supplier<Integer> getter;
            private final java.util.function.Consumer<Integer> setter;
            private final String label;
            
            CycleWidget(String label, String[] options, java.util.function.Supplier<Integer> getter, java.util.function.Consumer<Integer> setter) {
                this.label = label;
                this.options = options;
                this.getter = getter;
                this.setter = setter;
                this.button = Button.builder(Component.empty(), b -> {
                    setter.accept((getter.get() + 1) % options.length);
                }).bounds(0, 0, 100, 20).build();
            }
            
            @Override
            void render(net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int width, int height, int mouseX, int mouseY, float partialTick) {
                button.setX(x);
                button.setY(y);
                button.setWidth(width);
                button.setMessage(Component.literal(label + ": " + options[getter.get()]));
                button.render(graphics, mouseX, mouseY, partialTick);
            }
            
            @Override
            List<? extends GuiEventListener> getChildren() { return List.of(button); }
            
            @Override
            List<? extends NarratableEntry> getNarratables() { return List.of(button); }
        }
    }
}
