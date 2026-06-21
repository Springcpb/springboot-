package org.example.smartmedicine.controller;

import jakarta.servlet.http.HttpSession;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFShape;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFShape;
import org.example.smartmedicine.entity.Medicine;
import org.example.smartmedicine.entity.User;
import org.example.smartmedicine.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class MedicineController {

    @Autowired
    private MedicineService service;

    private static final int PAGE_SIZE = 10;
    private static final Path IMAGE_UPLOAD_DIR = Paths.get(System.getProperty("user.dir"), "uploads", "images");

    @GetMapping("/medicine")
//    medicine是一个标签，前端通过这个标签来调用这个controller方法
    public String list(HttpSession session, Model model,
//    session是HTTP会话对象，用于保存用户信息，比如用户名、密码、角色等，可以是实现如果没有登录则不能到达首页，即请求拦截
                      @RequestParam(value = "category", required = false) String category,
                      @RequestParam(value = "name", required = false) String name,
//                      @RequestParam一个用来请求参数的注解，对比单纯的将参数类型放在这里明确的点出来具体参数，以及表示参数是否必须参与请求，以及可以设置默认值
                      @RequestParam(value = "page", defaultValue = "1") int page) {

        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }
//        session判断，保证安全性，防止没有登录就访问首页

        List<Medicine> medicines;
//        声明一个药品列表变量，用于保存查询到的药品列表
        int totalCount;

        if (category != null && !category.isEmpty() && name != null && !name.isEmpty()) {
            medicines = service.findByCategoryAndNameAndPage(category, name, page, PAGE_SIZE);
            totalCount = service.getTotalCountByCategoryAndName(category, name);
        } else if (category != null && !category.isEmpty()) {
            medicines = service.findByCategoryAndPage(category, page, PAGE_SIZE);
            totalCount = service.getTotalCountByCategory(category);
        } else if (name != null && !name.isEmpty()) {
            medicines = service.findByNameAndPage(name, page, PAGE_SIZE);
              totalCount = service.getTotalCountByName(name);
        } else {
            medicines = service.findByPage(page, PAGE_SIZE);
            totalCount = service.getTotalCount();
        }
//       多条件查询，通过类型等是否为空来进行查询
//        类型姓名都有
//        只有类型
//        只有姓名
//        啥也没有直接全部查询

        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);
//        用来分页的计算，总药品数除以每页显示的条数，得到总页数，Math.ceil向上取正，不够一页的也按照一页；来计算总页数

        model.addAttribute("list", medicines);
        model.addAttribute("category", category);
        model.addAttribute("keyword", name);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
//        通过model将数据传递给前端

        return "medicine";
//        返回medicine的html前端显示
    }

    @GetMapping("/add")
    public String addPage(HttpSession session){
        User user = (User) session.getAttribute("user");
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
//            若是不加redirect，URL仍然是/add，用户刷新的话会从新提交表单，若是加上则不会有这样的问题，URL变成/medicine
//            在post提交请求时候以及权限拦截的时候会使用redirect
        }
        return "addMedicine";
    }

    @PostMapping("/add")
    public String add(Medicine m, @RequestParam("imageFile") MultipartFile imageFile, RedirectAttributes attr, HttpSession session){
        User user = (User) session.getAttribute("user");
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
        }

        if(m.getName() == null || m.getName().trim().equals("")){
            attr.addFlashAttribute("msg","药品名称不能为空！");
            return "redirect:/add";
        }

        if(m.getPrice() == null){
            attr.addFlashAttribute("msg","价格不能为空！");
            return "redirect:/add";
        }

        try {
            String imageUrl = saveImageFile(imageFile);
            if (imageUrl != null) {
                m.setImageUrl(imageUrl);
            }
        } catch (IllegalArgumentException | IOException e) {
            attr.addFlashAttribute("msg", e.getMessage());
            return "redirect:/add";
        }

        service.add(m);
        attr.addFlashAttribute("msg","添加成功！");
        return "redirect:/medicine";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") int id, RedirectAttributes attr, HttpSession session){
        User user = (User) session.getAttribute("user");
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
        }
        
        service.delete(id);
        attr.addFlashAttribute("msg","删除成功！");
        return "redirect:/medicine";
    }

    @GetMapping("/edit")
    public String editPage(@RequestParam("id") int id, Model model, HttpSession session){
        User user = (User) session.getAttribute("user");
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
        }
        
        model.addAttribute("m", service.findById(id));
        return "editMedicine";
    }

    @PostMapping("/update")
    public String update(Medicine m, @RequestParam("imageFile") MultipartFile imageFile, RedirectAttributes attr, HttpSession session){
        User user = (User) session.getAttribute("user");
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
        }

        if(m.getName() == null || m.getName().trim().equals("")){
            attr.addFlashAttribute("msg","药品名称不能为空！");
            return "redirect:/edit?id=" + m.getId();
        }

        if(m.getPrice() == null){
            attr.addFlashAttribute("msg","价格不能为空！");
            return "redirect:/edit?id=" + m.getId();
        }

        Medicine existing = service.findById(m.getId());
        if (existing == null) {
            attr.addFlashAttribute("msg","药品不存在，请刷新后重试");
            return "redirect:/medicine";
        }

        try {
            String imageUrl = saveImageFile(imageFile);
            if (imageUrl != null) {
                m.setImageUrl(imageUrl);
            } else {
                m.setImageUrl(existing.getImageUrl());
            }
        } catch (IllegalArgumentException | IOException e) {
            attr.addFlashAttribute("msg", e.getMessage());
            return "redirect:/edit?id=" + m.getId();
        }

        service.update(m);
        attr.addFlashAttribute("msg","修改成功！");
        return "redirect:/medicine";
    }

    @GetMapping("/import")
    public String importPage(HttpSession session){
        User user = (User) session.getAttribute("user");
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
        }
        return "importMedicine";
    }

    @PostMapping("/import/excel")
    public String importExcel(@RequestParam("file") MultipartFile file,
                              RedirectAttributes attr,
                              HttpSession session){
        User user = (User) session.getAttribute("user");
//         RedirectAttributes attr, 是一个小纸条能用来表示跳转页面的提示信息，比如跳转成功后，提示“导入成功”
        if(user == null || user.getRole() != 1) {
            return "redirect:/medicine";
        }

        if(file.isEmpty()){
            attr.addFlashAttribute("msg", "请选择要上传的文件！");
            return "redirect:/import";
        }

        String fileName = file.getOriginalFilename();
        if(fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))){
            attr.addFlashAttribute("msg", "只支持 Excel 文件（.xlsx 或 .xls）！");
            return "redirect:/import";
        }
//        上传的不是excel文件

        try {
            List<Medicine> medicines = parseExcel(file.getInputStream());

//            parse = 解析，parseExcel = 解析 Excel
//            file.getInputStream()，意思是把上传的 Excel 文件，变成程序能读的数据流

            if(medicines.isEmpty()){
                attr.addFlashAttribute("msg", "文件中没有有效数据！请检查 Excel 格式是否正确。");
                return "redirect:/import";
            }

            int count = service.batchAdd(medicines);
            attr.addFlashAttribute("msg", "成功导入 " + count + " 条药品数据！");
            return "redirect:/medicine";

        } catch (Exception e) {
            attr.addFlashAttribute("msg", "导入失败：" + e.getMessage());
            e.printStackTrace();
//              e.printStackTrace();会将崩溃、错误、异常等打印到控制台中
            return "redirect:/import";
        }
//        attr.addFlashAttribute（），是一个小纸条能用来表示跳转页面的提示信息，比如跳转成功后，提示“导入成功”
    }

    private List<Medicine> parseExcel(InputStream inputStream) throws Exception {
        List<Medicine> medicines = new ArrayList<>();
//        创建一个药品链表，用来存放解析的excel文件的数据药品
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
//        Workbook = 整个 Excel 文件（用上传的流创建）
            Sheet sheet = workbook.getSheetAt(0);
//        获取excel中的第一个sheet，默认下标为0
            Map<Integer, PictureData> pictureMap = extractPictureMap(sheet);

//         循环遍历 Excel 行
//    i = 1：跳过第 0 行（表头：名称、分类、价格、描述）
//    i <= 最后一行号：循环所有数据行

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
//            获取当前行
            if (row == null) continue;
//          若是为空则跳过该行


            // ========== 开始读取这一行的每一列 ==========
            // 创建一个空药品对象，用来装当前行的数据
            Medicine medicine = new Medicine();

            Cell nameCell = row.getCell(0);
            if (nameCell != null) {
//                单元格不为空才解析
                medicine.setName(getCellValue(nameCell));
            }
//            将解析的内容设置到药品对象中



//              第一行药品的种类
            Cell categoryCell = row.getCell(1);
            if (categoryCell != null) {
                medicine.setCategory(getCellValue(categoryCell));
            }

//            第二行药品的价格
            Cell priceCell = row.getCell(2);
//            将解析的内容设置成字符串
            if (priceCell != null) {
                String priceStr = getCellValue(priceCell);
//                若是字符串不是空才将其转化为数字
                if (priceStr != null && !priceStr.trim().isEmpty()) {
                    try {
                        medicine.setPrice(Double.parseDouble(priceStr));
                    } catch (NumberFormatException e) {
                        // 价格格式错误，不是数字，跳过该行或设为null
                    }
                }
            }

//            第三行药品的描述
            Cell descCell = row.getCell(3);
            if (descCell != null) {
                medicine.setDescription(getCellValue(descCell));
            }

            Cell imageNameCell = row.getCell(4);
            String imageName = imageNameCell == null ? null : getCellValue(imageNameCell);
            PictureData pictureData = pictureMap.get(i);
            if (pictureData != null) {
                String imageUrl = savePictureData(pictureData, i);
                medicine.setImageUrl(imageUrl);
            } else if (imageName != null && !imageName.trim().isEmpty()) {
                throw new IllegalArgumentException("Excel 中第 " + (i + 1) + " 行未检测到嵌入图片，请将图片直接插入第 5 列。当前仅支持单个 Excel 文件中嵌入图片的导入方式。");
            }

//            读取内容

//            只有药品名字不为空才加入
            if (medicine.getName() != null && !medicine.getName().trim().isEmpty()) {
                medicines.add(medicine);
            }
        }

//        关闭Excel文件，释放文件
            return medicines;
        }
    }

    private Map<Integer, PictureData> extractPictureMap(Sheet sheet) {
        Map<Integer, PictureData> pictureMap = new HashMap<>();
        if (sheet instanceof XSSFSheet) {
            XSSFSheet xssfSheet = (XSSFSheet) sheet;
            XSSFDrawing drawing = xssfSheet.getDrawingPatriarch();
            if (drawing != null) {
                for (XSSFShape shape : drawing.getShapes()) {
                    if (shape instanceof XSSFPicture) {
                        XSSFPicture picture = (XSSFPicture) shape;
                        XSSFClientAnchor anchor = picture.getClientAnchor();
                        if (anchor != null) {
                            pictureMap.put(anchor.getRow1(), picture.getPictureData());
                        }
                    }
                }
            }
        } else if (sheet instanceof HSSFSheet) {
            HSSFSheet hssfSheet = (HSSFSheet) sheet;
            HSSFPatriarch patriarch = hssfSheet.getDrawingPatriarch();
            if (patriarch != null) {
                for (HSSFShape shape : patriarch.getChildren()) {
                    if (shape instanceof HSSFPicture) {
                        HSSFPicture picture = (HSSFPicture) shape;
                        HSSFClientAnchor anchor = picture.getClientAnchor();
                        if (anchor != null) {
                            pictureMap.put(anchor.getRow1(), picture.getPictureData());
                        }
                    }
                }
            }
        }
        return pictureMap;
    }

    private String savePictureData(PictureData pictureData, int rowIndex) throws IOException {
        if (pictureData == null) {
            return null;
        }
        String extension = pictureData.suggestFileExtension();
        if (extension == null || extension.isBlank()) {
            extension = "png";
        }
        if (!Files.exists(IMAGE_UPLOAD_DIR)) {
            Files.createDirectories(IMAGE_UPLOAD_DIR);
        }
        String fileName = UUID.randomUUID().toString() + "." + extension;
        Path targetPath = IMAGE_UPLOAD_DIR.resolve(fileName);
        Files.write(targetPath, pictureData.getData());
        return "/images/" + fileName;
    }

    private String saveImageFile(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        String originalFilename = imageFile.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("请上传有效的图片文件");
        }

        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }
        if (extension.isBlank()) {
            extension = ".jpg";
        }

        if (!Files.exists(IMAGE_UPLOAD_DIR)) {
            Files.createDirectories(IMAGE_UPLOAD_DIR);
        }

        String fileName = UUID.randomUUID().toString() + extension;
        Path targetPath = IMAGE_UPLOAD_DIR.resolve(fileName);
        imageFile.transferTo(targetPath);
        return "/images/" + fileName;
    }

    /**
     * 工具方法：统一读取 Excel 单元格的值（自动识别类型）
     */
    private String getCellValue(Cell cell) {
        if (cell == null) return null;

//        用来判断内容类型，根据类型来读取单元格的值
        switch (cell.getCellType()) {
//            文本类型直接转化为字符串
            case STRING:
                return cell.getStringCellValue();
//                若是日期类型，则转化为日期字符串，或者是数字
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
//                    若是普通的数字，则转化为字符串
                    return String.valueOf((long) cell.getNumericCellValue());
                }
//                布尔类型
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
//                若是公式本身则返回公式
            case FORMULA:
                return cell.getCellFormula();
//                其他类型则返回null
            default:
                return null;
        }
    }
}

//总的来说：parseExcel = 把 Excel 表格 → 药品集合
//for(int i=1) = 跳过表头，从第二行开始读数据
//        getCellValue = 统一读取单元格内容（自动识别文本、数字、日期）