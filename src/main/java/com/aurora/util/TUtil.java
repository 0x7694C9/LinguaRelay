package com.aurora.util;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Modifying;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Random;

public class TUtil
{
    private static final MiniMessage MINI_MESSAGE = MiniMessage.builder().tags(TagResolver.builder()
            .resolver(StandardTags.defaults())
            .resolver(TagResolver.resolver("randomize", RandomColorTag.randomColorTag))
            .build()).build();
    private static final Random RANDOM = new Random();

    public static Component miniMessage(String message, TagResolver... placeholders)
    {
        return MINI_MESSAGE.deserialize(message, placeholders);
    }

    public static class RandomColorTag implements Modifying
    {
        @Getter
        private static final RandomColorTag randomColorTag = new RandomColorTag();

        @Override
        public Component apply(@NotNull Component current, int depth)
        {
            if (current instanceof TextComponent textComponent)
            {
                return Component.join(JoinConfiguration.spaces(), Arrays.stream(textComponent.content().split(" "))
                        .map(text -> Component.text(text).colorIfAbsent(TextColor.color(randomNumber(0, 255),
                                randomNumber(0, 255), randomNumber(0, 255)))).toList());
            }

            return current;
        }
    }

    public static int randomNumber(int min, int max)
    {
        if (min > max)
        {
            throw new IllegalArgumentException("Numbers are flipped. Max < min.");
        }

        return RANDOM.nextInt(min, max);
    }
}
