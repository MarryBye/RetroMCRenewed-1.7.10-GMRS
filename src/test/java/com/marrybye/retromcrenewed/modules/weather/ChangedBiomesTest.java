package com.marrybye.retromcrenewed.modules.weather;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import net.minecraft.world.biome.BiomeGenBase;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.weather.client.OriginalBiomes;
import com.marrybye.retromcrenewed.modules.weather.network.OriginalBiomesMessage;
import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class ChangedBiomesTest {

    @Test
    public void clientLearnsTheLandBelowAChangedBiome() {
        OriginalBiomesMessage sent = new OriginalBiomesMessage(-2, 3);
        assertTrue(sent.isEmpty());
        sent.add(5 << 4 | 15, BiomeGenBase.icePlains);
        sent.add(255, BiomeGenBase.desert);
        ByteBuf buffer = Unpooled.buffer();
        sent.toBytes(buffer);
        OriginalBiomesMessage received = new OriginalBiomesMessage();
        received.fromBytes(buffer);
        assertTrue(!buffer.isReadable());

        OriginalBiomes.put(received.getChunkX(), received.getChunkZ(), received.getIds());
        assertSame(BiomeGenBase.icePlains, OriginalBiomes.get(-32 + 15, 48 + 5));
        assertSame(BiomeGenBase.desert, OriginalBiomes.get(-17, 63));
        assertNull(OriginalBiomes.get(-32, 48));
        assertNull(OriginalBiomes.get(0, 0));
    }

    @Test
    public void otherBiomesKeepTheirWeather() {
        assertSame(BiomeGenBase.jungle, ChangedBiomes.getForWeather(null, 0, 0, BiomeGenBase.jungle));
    }
}
