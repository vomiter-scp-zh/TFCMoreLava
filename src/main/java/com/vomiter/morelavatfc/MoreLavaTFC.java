package com.vomiter.morelavatfc;

import com.mojang.logging.LogUtils;
import com.vomiter.morelavatfc.core.LavaLikeFluidType;
import com.vomiter.morelavatfc.core.ModFluids;
import com.vomiter.morelavatfc.data.ModFluidTags;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(MoreLavaTFC.MOD_ID)
public class MoreLavaTFC
{
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "morelavatfc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MoreLavaTFC(ModContainer mod, IEventBus modBus)
    {
        ModFluids.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(ModFluids::onCommonSetup);

        modBus.addListener(ModFluidTags::onGatherData);

        if(FMLEnvironment.dist == Dist.CLIENT){
            modBus.addListener(LavaLikeFluidType::onRegisterClientExtensions);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

}
