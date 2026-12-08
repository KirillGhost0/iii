package com.industrialprotection;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

@Mod(IndustrialProtection.ID)
public final class IndustrialProtection {
    public static final String ID = "industrialprotection";
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<ShieldMenu>> SHIELD_MENU = MENUS.register("shield",()->new net.minecraft.world.inventory.MenuType<>(ShieldMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    public static final RegistryObject<ShieldBlock> MK1 = block("suppressor_mk1", 0);
    public static final RegistryObject<ShieldBlock> MK2 = block("suppressor_mk2", 1);
    public static final RegistryObject<ShieldBlock> MK3 = block("suppressor_mk3", 2);
    public static final RegistryObject<BlockEntityType<ShieldBE>> BE = BES.register("suppressor", () -> BlockEntityType.Builder.of(ShieldBE::new,MK1.get(),MK2.get(),MK3.get()).build(null));
    private static RegistryObject<ShieldBlock> block(String name, int tier) {
        var b = BLOCKS.register(name, () -> new ShieldBlock(tier));
        ITEMS.register(name, () -> new BlockItem(b.get(),new Item.Properties()));
        return b;
    }
    public IndustrialProtection() {
        IEventBus bus=FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus); ITEMS.register(bus); BES.register(bus); MENUS.register(bus);
        bus.addListener(this::tab);
    }
    private void tab(BuildCreativeModeTabContentsEvent e) {
        if(e.getTabKey().equals(CreativeModeTabs.REDSTONE_BLOCKS)) { e.accept(MK1.get()); e.accept(MK2.get()); e.accept(MK3.get()); }
    }
}
