package net.pochi.pochimod.entity;

import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.*;
import net.pochi.pochimod.entity.projectile.DecoyTailEntity;
import net.pochi.pochimod.entity.projectile.SummonedClioneEntity;

import static net.pochi.pochimod.entity.ModEntityTypes.*;

/** エンティティの属性（体力、速さなど）。Mob を足したら、ここにも登録しないと出したときに落ちる */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class ModEntityAttributes {

    private ModEntityAttributes() {}

    @SubscribeEvent
    public static void register(EntityAttributeCreationEvent event) {
        event.put(SPARROW.get(), SparrowEntity.setAttributes());
        event.put(DEER.get(), DeerEntity.setAttributes());
        event.put(DOE.get(), DoeEntity.setAttributes());
        event.put(SAKABAN.get(), Sakaban.setAttributes());
        event.put(CICADA.get(), Cicada.setAttributes());
        event.put(DRAGONFLY.get(), Dragonfly.setAttributes());
        event.put(BUTTERFLY.get(), Butterfly.setAttributes());
        event.put(LONG_TIT.get(), LongTailTit.setAttributes());
        event.put(SEAL.get(), GiantOtter.createAttributes().build());
        event.put(HERMIT_CRAB.get(), Chicken.createAttributes().build());
        event.put(MINI_HIPO.get(), MiniHipo.createAttributes().build());
        event.put(MONGOOSE.get(), Wolf.createAttributes().build());
        event.put(ANT.get(), Wolf.createAttributes().build());
        event.put(ETUPIRKA.get(), Etupirka.setAttributes());
        event.put(SNAKE.get(), Silverfish.createAttributes().build());
        event.put(PEACOCK.get(), Peacock.setAttributes());
        event.put(BURROWING_OWL.get(), SparrowEntity.setAttributes());
        event.put(FOLIVORE.get(), SparrowEntity.setAttributes());
        event.put(GUYANA_RUPICOLA.get(), SparrowEntity.setAttributes());
        event.put(GIANT_OTTER.get(), GiantOtter.setAttributes());
        event.put(HARPY_EAGLE.get(), HarpyEagle.setAttributes());
        event.put(PERISSO.get(), SparrowEntity.setAttributes());
        event.put(RATEL.get(), Wolf.createAttributes().build());
        event.put(MUSK_CAT.get(), Wolf.createAttributes().build());
        event.put(WOMBAT.get(), Wolf.createAttributes().build());
        event.put(BEAVER.get(), GiantOtter.setAttributes());
        event.put(HAMMER_HEAD.get(), Dolphin.createAttributes().build());
        event.put(LEAFY_SEA.get(), Dolphin.createAttributes().build());
        event.put(KIWI.get(), Chicken.createAttributes().build());
        event.put(ROCK_PENGUIN.get(), GiantOtter.setAttributes());
        event.put(SKUNK.get(), Wolf.createAttributes().build());
        event.put(STURGEON.get(), Dolphin.createAttributes().build());
        event.put(QUOKKA.get(), Wolf.createAttributes().build());
        event.put(WOOD_PECKER.get(), SparrowEntity.setAttributes());

        event.put(FELIS.get(), Wolf.createAttributes().build());
        event.put(FRUIT_FLY.get(), Bee.createAttributes().build());
        event.put(INDICATOR_IDAE.get(), SparrowEntity.setAttributes());
        event.put(MANTIS_SHRIMP.get(), MantisShrimp.createAttributes().build());
        event.put(MEERKAT.get(), Wolf.createAttributes().build());
        event.put(PALLAS_CAT.get(), Wolf.createAttributes().build());
        event.put(PANGOLIN.get(), Wolf.createAttributes().build());
        event.put(PORCUPINE.get(), Wolf.createAttributes().build());
        event.put(TAPIR.get(), Wolf.createAttributes().build());

        event.put(BETTA.get(), Betta.createMobAttributes().build());
        //event.put(ALBATROSS.get(), HarpyEagle.setAttributes());
        event.put(IBERIAN_PIG.get(), IberianPig.createAttributes().build());
        event.put(EMU.get(), Emu.createAttributes().build());
        event.put(CAPYBARA.get(), Capybara.createAttributes().build());
        event.put(CHAMELEON.get(), Chameleon.createAttributes().build());
        event.put(PLATYPUS.get(), Wolf.createAttributes().build());
        event.put(GIRAFFE.get(), Giraffe.createAttributes().build());
        event.put(CLIONE.get(), Clione.createAttributes().build());
        event.put(SOOTY_SHEARWATER.get(), SootyShearwater.createAttributes().build());
        event.put(ASIAN_BEAR.get(), AsianBear.createAttributes().build());
        event.put(ELECTRIC_CATFISH.get(), ElectricCatfish.createAttributes().build());
        event.put(FLOWER_MANTIS.get(), Wolf.createAttributes().build());
        event.put(CASSOWARY.get(), Cassowary.createAttributes().build());
        event.put(ANCIENT_LIZARD.get(), AncientLizard.createAttributes().build());
        event.put(MOLE.get(), Mole.createAttributes().build());
        event.put(URAL_OWL.get(), HarpyEagle.setAttributes());
        event.put(LEOPARD_GECKO.get(), LeopardGecko.createAttributes().build());
        event.put(CROCODILE.get(), Wolf.createAttributes().build());
        event.put(RHINO.get(), Rhino.createAttributes().build());
        event.put(SQUIRREL.get(), Squirrel.createAttributes().build());
        event.put(FLAMINGO.get(), Flamingo.createAttributes().build());
        event.put(YAKUSHIMA_AKAKOKKO.get(), YakushimaAkakokko.createAttributes().build());
        event.put(YAKUSHIMA_DEER.get(), YakushimaDeer.createAttributes().build());
        event.put(OCTOPUS.get(), Octopus.createAttributes().build());
        event.put(WOBBEGONG.get(), Wobbegong.createAttributes().build());
        event.put(YAKUSHIMA_MOUSE.get(), YakushimaMouse.createAttributes().build());

        event.put(ORE_SEARCH.get(), Zombie.createAttributes().build());
        event.put(DIRT_GOLEM.get(), DirtGolem.createAttributes().build());
        event.put(PICKAXE_HEAD.get(), IronGolem.createAttributes().build());
        event.put(SUMMONED_CLIONE.get(), SummonedClioneEntity.createAttributes().build());
        event.put(DECOY_TAIL.get(), DecoyTailEntity.createAttributes().build());
    }
}
