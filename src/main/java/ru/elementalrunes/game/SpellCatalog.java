package ru.elementalrunes.game;

import java.util.List;
import java.util.Map;

public final class SpellCatalog {
    public enum Shape { LINE, WAVE, ZIGZAG, CIRCLE, SPIRAL, RECTANGLE }
    public record SpellInfo(String element, Shape shape, String id, String title, String description) {}

    private static final Map<String, List<SpellInfo>> SPELLS = Map.of(
        "earth", List.of(
            spell("earth", Shape.RECTANGLE, "stone_wall", "Каменная стена", "Поднимает перед вами защитную стену из камня."),
            spell("earth", Shape.ZIGZAG, "stone_strike", "Каменный удар", "Поражает цель по направлению взгляда и отбрасывает её."),
            spell("earth", Shape.CIRCLE, "granite_skin", "Гранитная кожа", "Даёт сопротивление урону на несколько секунд.")),
        "fire", List.of(
            spell("fire", Shape.SPIRAL, "fireball", "Огненный сгусток", "Взрыв без разрушения блоков и поджигание цели."),
            spell("fire", Shape.CIRCLE, "fire_ring", "Огненное кольцо", "Обжигает ближайших противников вокруг вас."),
            spell("fire", Shape.ZIGZAG, "flame_wave", "Волна пламени", "Проводит огненный импульс перед вами.")),
        "water", List.of(
            spell("water", Shape.WAVE, "water_jet", "Водяная струя", "Бьёт выбранную цель потоком воды."),
            spell("water", Shape.CIRCLE, "tidal_guard", "Приливная защита", "На короткое время усиливает защиту и даёт дыхание под водой."),
            spell("water", Shape.SPIRAL, "geyser", "Гейзер", "Подбрасывает существ в области перед вами.")),
        "wind", List.of(
            spell("wind", Shape.SPIRAL, "wind_flight", "Полёт", "Позволяет летать в течение нескольких секунд."),
            spell("wind", Shape.WAVE, "gust", "Порыв ветра", "Отбрасывает существ перед вами сильным порывом."),
            spell("wind", Shape.LINE, "wind_dash", "Воздушный рывок", "Резко ускоряет вас в направлении взгляда.")),
        "lightning", List.of(
            spell("lightning", Shape.ZIGZAG, "lightning_strike", "Удар молнии", "Призывает молнию в точку под прицелом."),
            spell("lightning", Shape.CIRCLE, "blink", "Телепортация", "Перемещает вас к точке взгляда на расстояние до 24 блоков."),
            spell("lightning", Shape.LINE, "chain_spark", "Цепная искра", "Поражает до трёх ближайших противников."))
    );

    private static SpellInfo spell(String element, Shape shape, String id, String title, String description) {
        return new SpellInfo(element, shape, id, title, description);
    }

    public static List<SpellInfo> forElement(String element) { return SPELLS.getOrDefault(element, List.of()); }
    public static SpellInfo byShape(String element, Shape shape) {
        return forElement(element).stream().filter(s -> s.shape() == shape).findFirst().orElse(null);
    }
    public static boolean isElement(String element) { return SPELLS.containsKey(element); }
    private SpellCatalog() {}
}
