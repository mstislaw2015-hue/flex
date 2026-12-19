import os
from PIL import Image, ImageDraw

OUT = "src/main/resources/assets/minecraft/textures/gui"

PANEL = (255, 255, 255, 38)
EDGE = (255, 255, 255, 120)
SLOT = (0, 0, 0, 80)
SLOT_EDGE = (255, 255, 255, 70)
DARK = (0, 0, 0, 100)

def box(d, x, y, w, h, fill, edge):
    d.rectangle([x, y, x + w - 1, y + h - 1], fill=fill, outline=edge)

def slot(d, x, y):
    box(d, x - 1, y - 1, 18, 18, SLOT, SLOT_EDGE)

def save(img, name):
    path = os.path.join(OUT, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

def inventory():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    box(d, 0, 0, 176, 166, PANEL, EDGE)
    box(d, 25, 7, 52, 70, DARK, SLOT_EDGE)
    for i in range(4):
        slot(d, 8, 8 + 18 * i)
    slot(d, 77, 62)
    for r in range(2):
        for c in range(2):
            slot(d, 98 + 18 * c, 18 + 18 * r)
    slot(d, 154, 28)
    d.polygon([(134, 33), (146, 33), (146, 29), (152, 36), (146, 43), (146, 39), (134, 39)], fill=(255, 255, 255, 110))
    for r in range(3):
        for c in range(9):
            slot(d, 8 + 18 * c, 84 + 18 * r)
    for c in range(9):
        slot(d, 8 + 18 * c, 142)
    save(img, "container/inventory.png")

def creative_items():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    box(d, 0, 0, 195, 136, PANEL, EDGE)
    for r in range(5):
        for c in range(9):
            slot(d, 9 + 18 * c, 18 + 18 * r)
    for c in range(9):
        slot(d, 9 + 18 * c, 112)
    box(d, 174, 17, 14, 112, DARK, SLOT_EDGE)
    box(d, 232, 0, 12, 15, (255, 255, 255, 150), EDGE)
    box(d, 244, 0, 12, 15, (255, 255, 255, 50), SLOT_EDGE)
    save(img, "container/creative_inventory/tab_items.png")

def player_slots(d, ox, oy):
    for r in range(3):
        for c in range(9):
            slot(d, ox + 18 * c, oy + 18 * r)
    for c in range(9):
        slot(d, ox + 18 * c, oy + 58)

def window(w, h):
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    box(d, 0, 0, w, h, PANEL, EDGE)
    return img, d

def arrow(d, x, y):
    d.polygon([(x, y + 4), (x + 12, y + 4), (x + 12, y), (x + 22, y + 8), (x + 12, y + 16), (x + 12, y + 12), (x, y + 12)], fill=(255, 255, 255, 110))

def chest(rows, name):
    h = 114 + rows * 18
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    box(d, 0, 0, 176, h, PANEL, EDGE)
    for r in range(rows):
        for c in range(9):
            slot(d, 8 + 18 * c, 18 + 18 * r)
    player_slots(d, 8, 32 + rows * 18)
    save(img, name)

def crafting():
    img, d = window(176, 166)
    for r in range(3):
        for c in range(3):
            slot(d, 30 + 18 * c, 17 + 18 * r)
    arrow(d, 90, 35)
    slot(d, 124, 35)
    player_slots(d, 8, 84)
    save(img, "container/crafting_table.png")

def furnace(name):
    img, d = window(176, 166)
    slot(d, 56, 17)
    slot(d, 56, 53)
    arrow(d, 79, 34)
    slot(d, 116, 35)
    player_slots(d, 8, 84)
    save(img, name)

def anvil():
    img, d = window(176, 166)
    slot(d, 27, 47)
    slot(d, 76, 47)
    slot(d, 134, 47)
    box(d, 59, 20, 110, 16, DARK, SLOT_EDGE)
    player_slots(d, 8, 84)
    save(img, "container/anvil.png")

def dispenser():
    img, d = window(176, 166)
    for r in range(3):
        for c in range(3):
            slot(d, 62 + 18 * c, 17 + 18 * r)
    player_slots(d, 8, 84)
    save(img, "container/dispenser.png")

def hopper():
    img, d = window(176, 133)
    for c in range(5):
        slot(d, 44 + 18 * c, 20)
    player_slots(d, 8, 51)
    save(img, "container/hopper.png")

def brewing():
    img, d = window(176, 166)
    slot(d, 79, 17)
    slot(d, 56, 51)
    slot(d, 79, 58)
    slot(d, 102, 51)
    slot(d, 17, 17)
    player_slots(d, 8, 84)
    save(img, "container/brewing_stand.png")

def enchanting():
    img, d = window(176, 166)
    slot(d, 15, 47)
    slot(d, 35, 47)
    for i in range(3):
        box(d, 60, 14 + 19 * i, 108, 19, DARK, SLOT_EDGE)
    player_slots(d, 8, 84)
    save(img, "container/enchanting_table.png")

if __name__ == "__main__":
    inventory()
    creative_items()
    chest(3, "container/generic_54.png")
    crafting()
    furnace("container/furnace.png")
    furnace("container/smoker.png")
    furnace("container/blast_furnace.png")
    anvil()
    dispenser()
    hopper()
    brewing()
    enchanting()
    print("glass textures done")
