import os
from PIL import Image

OUT = "src/main/resources/assets/minecraft/textures/gui"

def pause_background():
    img = Image.new("RGBA", (16, 16), (20, 24, 40, 110))
    os.makedirs(OUT, exist_ok=True)
    img.save(os.path.join(OUT, "menu_background.png"))

if __name__ == "__main__":
    pause_background()
    print("pause glass done")
