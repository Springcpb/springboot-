from pathlib import Path
from openpyxl import Workbook
from openpyxl.drawing.image import Image as XLImage
from PIL import Image, ImageDraw, ImageFont
import random

home = Path.home()
desk = home / 'Desktop' / 'MedicineImportSample10'
desk.mkdir(parents=True, exist_ok=True)
images_dir = desk / 'images'
images_dir.mkdir(parents=True, exist_ok=True)

wb = Workbook()
ws = wb.active
ws.title = 'Medicines'
ws.append(['药品名称', '分类', '价格', '描述', '图片'])

categories = ['感冒', '止痛', '消炎', '补气', '清热', '安神', '护肝', '降压', '糖尿病', '消化']
keywords = ['片', '胶囊', '颗粒', '滴丸', '栓剂', '液', '丸']
desc_templates = [
    '适用于轻度%s症状，使用方便安全。',
    '主要功效：%s。老少皆宜。',
    '专为%s患者设计，温和不刺激。',
    '快速缓解%s问题，提升生活质量。',
    '经典配方，稳固%s功能。',
    '日常备药，预防%s回潮。'
]

for i in range(1, 11):
    category = random.choice(categories)
    name = f"{category}{random.choice(keywords)}{i:02d}"
    price = round(random.uniform(15, 199), 2)
    desc = random.choice(desc_templates) % category
    image_name = f"medicine_{i:02d}.png"
    ws.append([name, category, price, desc, image_name])

    img = Image.new('RGB', (240, 180), color=(random.randint(100, 255), random.randint(100, 255), random.randint(100, 255)))
    draw = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype('arial.ttf', 24)
    except Exception:
        font = ImageFont.load_default()
    text = name
    bbox = draw.textbbox((0, 0), text, font=font)
    w = bbox[2] - bbox[0]
    h = bbox[3] - bbox[1]
    draw.text(((240 - w) / 2, (180 - h) / 2), text, fill='black', font=font)
    image_path = images_dir / image_name
    img.save(image_path)

    excel_image = XLImage(str(image_path))
    excel_image.width = 120
    excel_image.height = 90
    cell = f'E{i+1}'
    ws.add_image(excel_image, cell)
    ws.row_dimensions[i+1].height = 70

ws.column_dimensions['A'].width = 20
ws.column_dimensions['B'].width = 10
ws.column_dimensions['C'].width = 10
ws.column_dimensions['D'].width = 40
ws.column_dimensions['E'].width = 18

excel_path = desk / 'Medicine_Import_10.xlsx'
wb.save(excel_path)
print(f'Created {excel_path}')
print(f'Created {len(list(images_dir.glob("*.png")))} images in {images_dir}')
