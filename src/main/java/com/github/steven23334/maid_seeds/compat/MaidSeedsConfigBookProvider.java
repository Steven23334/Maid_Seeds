package com.github.steven23334.maid_seeds.compat;

import com.github.steven23334.maid_seeds.item.ModItems;
import com.github.steven23334.maid_seeds.network.RequestMaidModelSelectorC2SPacket;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookEntries;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider;
import com.github.steven23334.steven_mod_api.configbook.ConfigCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * 把原先“女仆种子模型选择器”物品的功能接入 Steven's Mod API 的配置书。
 * <p>
 * 配置书界面里的这条按钮会向服务端请求该玩家已保存的模型选择，
 * 服务端回复 {@code OpenMaidModelSelectorS2CPacket} 后客户端打开原本的模型选择界面。
 */
public final class MaidSeedsConfigBookProvider implements ConfigBookProvider {

    public static final String PROVIDER_ID = "maid_seeds";
    public static final String MODEL_SELECTOR_CATEGORY = "model_selector";

    @Override
    public String id() {
        return PROVIDER_ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("config.maid_seeds.title");
    }

    @Override
    public Component description() {
        return Component.translatable("config.maid_seeds.description");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(ModItems.MAID_SEED.get());
    }

    @Override
    public List<ConfigCategory> categories() {
        return List.of(new ConfigCategory(
                MODEL_SELECTOR_CATEGORY,
                Component.translatable("config.maid_seeds.category.model_selector"),
                Component.translatable("config.maid_seeds.category.model_selector.desc"),
                List.of(ConfigBookEntries.action(
                        Component.translatable("config.maid_seeds.option.model_selector"),
                        Component.translatable("config.maid_seeds.option.model_selector.desc"),
                        Component.translatable("config.maid_seeds.option.model_selector.button"),
                        () -> PacketDistributor.sendToServer(new RequestMaidModelSelectorC2SPacket())))));
    }
}
