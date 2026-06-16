package com.example.chinesecostumeevolution.util;

import com.example.chinesecostumeevolution.entity.Image;
import com.example.chinesecostumeevolution.entity.Product;
import com.example.chinesecostumeevolution.repository.ImageRepository;
import com.example.chinesecostumeevolution.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ImageImportUtil {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ProductRepository productRepository;

    private static final String IMAGE_DIR = "frontend/image";

    // 购物目录商品名称生成器
    private static final String[] MODERN_HANFU_NAMES = {
            "现代汉服改良版-云想衣裳",
            "传统元素连衣裙-花好月圆",
            "中式刺绣外套-锦绣前程",
            "民国风汉服-花样年华",
            "古典花纹上衣-清风徐来",
            "现代唐装-盛世华章",
            "中式盘扣衬衫-雅韵天成",
            "传统图案卫衣-古韵今风",
            "中国风外套-国色天香",
            "古典刺绣长裙-珠圆玉润",
            "现代汉服改良版-风华正茂",
            "中式立领衬衫-雅致天成",
            "传统花纹外套-金缕玉衣",
            "民国风上衣-流光溢彩",
            "中国风连衣裙-绝代风华",
            "古典元素卫衣-锦上添花",
            "现代汉服套装-气质如兰",
            "传统刺绣衬衫-雍容华贵",
            "中式花纹外套-清新脱俗",
            "民国风长裙-仪态万方",
            "现代汉服改良版-精致华丽",
            "传统元素连衣裙-舒适时尚",
            "中式刺绣外套-经典百搭",
            "民国风汉服-气质优雅",
            "古典花纹上衣-时尚大方",
            "现代唐装-高端大气",
            "中式盘扣衬衫-休闲舒适",
            "传统图案卫衣-简约时尚",
            "中国风外套-优雅得体",
            "古典刺绣长裙-精致华丽",
            "现代汉服改良版-古典韵味",
            "传统元素连衣裙-温婉大方",
            "中式刺绣外套-高端品质",
            "民国风汉服-优雅气质",
            "古典花纹上衣-简约经典",
            "现代唐装-时尚复古",
            "中式盘扣衬衫-传统工艺",
            "传统图案卫衣-舒适面料",
            "中国风外套-精美刺绣",
            "古典刺绣长裙-飘逸动人"
    };

    // 判断是否为中文名称
    private boolean isChineseName(String fileName) {
        // 移除文件扩展名
        String nameWithoutExt = fileName;
        int dotIndex = nameWithoutExt.lastIndexOf('.');
        if (dotIndex > 0) {
            nameWithoutExt = nameWithoutExt.substring(0, dotIndex);
        }
        // 检查是否包含中文字符
        for (char c : nameWithoutExt.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS ||
                Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS ||
                Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A) {
                return true;
            }
        }
        return false;
    }

    // 获取商品名称
    private String getProductName(String fileName, int index) {
        if (isChineseName(fileName)) {
            // 如果是中文名称，移除扩展名后返回
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0) {
                return fileName.substring(0, dotIndex);
            }
            return fileName;
        } else {
            // 如果是数字名称，使用预设的现代汉服名称
            return MODERN_HANFU_NAMES[index % MODERN_HANFU_NAMES.length];
        }
    }

    @Transactional
    public void importImages() {
        System.out.println("开始导入图片到数据库...");

        File rootDir = new File(IMAGE_DIR);
        if (!rootDir.exists() || !rootDir.isDirectory()) {
            System.out.println("图片目录不存在: " + IMAGE_DIR);
            return;
        }

        // 遍历所有时期文件夹
        File[] periodDirs = rootDir.listFiles(File::isDirectory);
        if (periodDirs == null) {
            System.out.println("没有找到时期文件夹");
            return;
        }

        List<Image> imagesToSave = new ArrayList<>();
        List<Product> productsToSave = new ArrayList<>();
        AtomicInteger modernHanfuIndex = new AtomicInteger(0);

        for (File periodDir : periodDirs) {
            String period = periodDir.getName();
            System.out.println("处理时期: " + period);

            // 先删除该时期的所有旧图片记录
            List<Image> oldImages = imageRepository.findByDynasty(period);
            if (!oldImages.isEmpty()) {
                imageRepository.deleteAll(oldImages);
                System.out.println("已删除 " + oldImages.size() + " 张旧的" + period + "图片");
            }

            // 如果是购物目录，还需要删除对应的现代汉服商品，避免重复
            if ("购物".equals(period)) {
                List<Product> oldProducts = productRepository.findByCategory("现代汉服");
                if (!oldProducts.isEmpty()) {
                    productRepository.deleteAll(oldProducts);
                    System.out.println("已删除 " + oldProducts.size() + " 个旧的现代汉服商品");
                }
            }

            // 遍历时期文件夹下的所有图片文件
            File[] imageFiles = periodDir.listFiles((dir, name) -> {
                String lowercaseName = name.toLowerCase();
                return lowercaseName.endsWith(".jpg") || lowercaseName.endsWith(".jpeg") || lowercaseName.endsWith(".png");
            });

            if (imageFiles != null) {
                for (File imageFile : imageFiles) {
                    // 确保文件存在且是正常的文件
                    if (imageFile.exists() && imageFile.isFile()) {
                        String imageName = imageFile.getName();
                        String imagePath = "image/" + period + "/" + imageName;

                        Image image = new Image();
                        String productName = "";

                        // 为购物目录生成合适的名称
                        if ("购物".equals(period)) {
                            productName = getProductName(imageName, modernHanfuIndex.getAndIncrement());
                            image.setName(productName);
                            image.setType("modern");
                            image.setDescription("现代汉服服饰，融合传统与现代元素");
                        } else {
                            image.setName(imageName);
                            image.setType("costume");
                            image.setDescription(period + "服饰图片");
                        }

                        image.setPath(imagePath);
                        image.setDynasty(period);
                        image.setUploadTime(LocalDateTime.now());
                        imagesToSave.add(image);
                        System.out.println("添加图片: " + imageName + " -> " + image.getName());

                        // 如果是购物目录，同时创建商品记录
                        if ("购物".equals(period)) {
                            Product product = new Product();
                            product.setName(productName);
                            product.setDescription("现代汉服服饰，融合传统与现代元素，做工精细，材质舒适");
                            int priceInt = 180 + (int) (Math.random() * 321);
                            product.setPrice(BigDecimal.valueOf(priceInt));
                            int stock = 10 + (int) (Math.random() * 91);
                            product.setStock(stock);
                            int sales = (int) (Math.random() * 500);
                            product.setSales(sales);
                            int views = 1000 + (int) (Math.random() * 5000);
                            product.setViews(views);
                            product.setImagePath(imagePath);
                            product.setCategory("现代汉服");
                            product.setCreateTime(LocalDateTime.now());
                            product.setUpdateTime(LocalDateTime.now());
                            productsToSave.add(product);
                            System.out.println("创建商品: " + productName + "，价格: ¥" + priceInt + "，库存: " + stock + "，销量: " + sales + "，浏览量: " + views);
                        }
                    }
                }
            }
        }

        // 保存到数据库
        if (!imagesToSave.isEmpty()) {
            imageRepository.saveAll(imagesToSave);
            System.out.println("成功导入 " + imagesToSave.size() + " 张图片到数据库");
        } else {
            System.out.println("没有图片需要导入");
        }

        // 保存商品到数据库
        if (!productsToSave.isEmpty()) {
            productRepository.saveAll(productsToSave);
            System.out.println("成功保存 " + productsToSave.size() + " 个商品到数据库");
        }

        System.out.println("图片导入完成!");
    }

    // 重新导入购物目录的所有图片（强制更新名称）
    public int reimportShoppingImages() {
        System.out.println("开始重新导入购物图片到数据库...");

        File shoppingDir = new File(IMAGE_DIR + File.separator + "购物");
        if (!shoppingDir.exists() || !shoppingDir.isDirectory()) {
            System.out.println("购物目录不存在: " + shoppingDir.getAbsolutePath());
            return 0;
        }

        // 删除旧的购物图片
        List<Image> oldImages = imageRepository.findByDynasty("购物");
        imageRepository.deleteAll(oldImages);
        System.out.println("已删除 " + oldImages.size() + " 张旧的购物图片");

        // 删除旧的现代汉服商品，避免重复
        List<Product> oldProducts = productRepository.findByCategory("现代汉服");
        if (!oldProducts.isEmpty()) {
            productRepository.deleteAll(oldProducts);
            System.out.println("已删除 " + oldProducts.size() + " 个旧的现代汉服商品");
        }

        // 重新导入所有购物图片
        File[] imageFiles = shoppingDir.listFiles((dir, name) -> {
            String lowercaseName = name.toLowerCase();
            return lowercaseName.endsWith(".jpg") || lowercaseName.endsWith(".jpeg") || lowercaseName.endsWith(".png");
        });

        List<Image> imagesToSave = new ArrayList<>();
        List<Product> productsToSave = new ArrayList<>();
        AtomicInteger index = new AtomicInteger(0);

        if (imageFiles != null) {
            for (File imageFile : imageFiles) {
                // 确保文件存在且是正常的文件
                if (imageFile.exists() && imageFile.isFile()) {
                    String imageName = imageFile.getName();
                    String imagePath = "image/购物/" + imageName;

                    // 创建Image实体
                    Image image = new Image();
                    String productName = getProductName(imageName, index.getAndIncrement());
                    image.setName(productName);
                    image.setPath(imagePath);
                    image.setDynasty("购物");
                    image.setType("modern");
                    image.setDescription("现代汉服服饰，融合传统与现代元素");
                    image.setUploadTime(LocalDateTime.now());
                    imagesToSave.add(image);
                    System.out.println("添加图片: " + imageName + " -> " + productName);

                    // 创建Product实体
                    Product product = new Product();
                    product.setName(productName);
                    product.setDescription("现代汉服服饰，融合传统与现代元素，做工精细，材质舒适");
                    // 生成随机价格，范围在180-500之间
                    int priceInt = 180 + (int) (Math.random() * 321);
                    product.setPrice(BigDecimal.valueOf(priceInt));
                    // 生成随机库存，范围在10-100之间
                    int stock = 10 + (int) (Math.random() * 91);
                    product.setStock(stock);
                    product.setImagePath(imagePath);
                    product.setCategory("现代汉服");
                    product.setCreateTime(LocalDateTime.now());
                    product.setUpdateTime(LocalDateTime.now());
                    productsToSave.add(product);
                    System.out.println("创建商品: " + productName + "，价格: ¥" + priceInt + "，库存: " + stock);
                }
            }
        }

        // 保存到数据库
        if (!imagesToSave.isEmpty()) {
            imageRepository.saveAll(imagesToSave);
            System.out.println("成功导入 " + imagesToSave.size() + " 张购物图片到数据库");
        }

        if (!productsToSave.isEmpty()) {
            System.out.println("开始保存商品数据，共 " + productsToSave.size() + " 个商品");
            try {
                List<Product> savedProducts = productRepository.saveAll(productsToSave);
                System.out.println("成功保存 " + savedProducts.size() + " 个商品到数据库");
                // 打印前5个商品的信息，以便确认保存成功
                for (int i = 0; i < Math.min(5, savedProducts.size()); i++) {
                    Product product = savedProducts.get(i);
                    System.out.println("商品 " + (i+1) + ": " + product.getName() + "，价格: ¥" + product.getPrice() + "，库存: " + product.getStock());
                }
            } catch (Exception e) {
                System.out.println("保存商品数据失败: " + e.getMessage());
                e.printStackTrace();
            }
        }

        return imagesToSave.size();
    }
}