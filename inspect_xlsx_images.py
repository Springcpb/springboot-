from openpyxl import load_workbook

wb = load_workbook(r'C:\Users\38574\Desktop\MedicineImportSample10\Medicine_Import_10.xlsx')
sheet = wb.active
print('count', len(sheet._images))
for idx, img in enumerate(sheet._images, 1):
    anchor = img.anchor
    frm = getattr(anchor, '_from', None)
    to = getattr(anchor, '_to', None)
    print(idx, getattr(frm, 'row', None), getattr(frm, 'col', None), type(anchor).__name__, getattr(to, 'row', None), getattr(to, 'col', None))
