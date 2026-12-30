import json
from pathlib import Path

root = Path("src/main/resources/assets/vapormotion")
model_dir = root / "models" / "item"

# Уменьшаем предметы в руках и слотах, сохраняя различимость деталей.
scales = {
    "thirdperson_righthand": 0.50,
    "thirdperson_lefthand": 0.50,
    "firstperson_righthand": 0.64,
    "firstperson_lefthand": 0.64,
    "gui": 0.70,
    "ground": 0.46,
    "fixed": 0.58,
}

for name in ("vapor_device", "nebula_vape", "wooden_pipe", "glass_pipe"):
    path = model_dir / f"{name}.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    display = data.setdefault("display", {})
    for context, scale in scales.items():
        transform = display.setdefault(context, {})
        transform["scale"] = [scale, scale, scale]
    # Более компактное удержание, особенно в режиме F5.
    for context in ("thirdperson_righthand", "thirdperson_lefthand"):
        display[context]["translation"] = [0.0, 2.0, 0.0]
    for context in ("firstperson_righthand", "firstperson_lefthand"):
        display[context]["translation"] = [1.0, 2.0, 1.0]
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

for lang, text in {"ru_ru": "Затяжка", "en_us": "Inhale"}.items():
    path = root / "lang" / f"{lang}.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    data["subtitles.vapormotion.vapor_inhale"] = text
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
