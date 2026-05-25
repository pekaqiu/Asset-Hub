package com.assethub.config;

import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.AssetType;
import com.assethub.domain.enums.NoticeStatus;
import com.assethub.domain.enums.OrderStatus;
import com.assethub.domain.enums.PaymentStatus;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.AssetSpec;
import com.assethub.domain.model.Category;
import com.assethub.domain.model.LicenseType;
import com.assethub.domain.model.Notice;
import com.assethub.domain.model.Order;
import com.assethub.domain.model.OrderItem;
import com.assethub.domain.model.User;
import com.assethub.repository.AssetRepository;
import com.assethub.repository.AssetSpecRepository;
import com.assethub.repository.CategoryRepository;
import com.assethub.repository.LicenseTypeRepository;
import com.assethub.repository.NoticeRepository;
import com.assethub.repository.OrderRepository;
import com.assethub.repository.UserRepository;
import com.assethub.service.BalanceLedgerService;
import com.assethub.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private static final String DEFAULT_PASSWORD = "123456";

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final BalanceLedgerService balanceLedgerService;

    @Bean
    CommandLineRunner initData(CategoryRepository categoryRepository,
                               LicenseTypeRepository licenseTypeRepository,
                               AssetRepository assetRepository,
                               AssetSpecRepository assetSpecRepository,
                               NoticeRepository noticeRepository,
                               OrderRepository orderRepository,
                               FileStorageService fileStorageService) {
        return args -> {
            upsertUser(
                    userRepository.findByUsername("admin"),
                    "admin",
                    "admin@assethub.local",
                    "系统管理员",
                    UserRole.ADMIN,
                    new BigDecimal("9999.00"),
                    null
            );

            User artist = upsertUser(
                    userRepository.findByUsername("artist"),
                    "artist",
                    "artist@assethub.local",
                    "自由画师阿洛",
                    UserRole.ARTIST,
                    new BigDecimal("1200.00"),
                    "擅长角色、场景与界面素材制作。"
            );

            User player = upsertUser(
                    userRepository.findByUsername("player"),
                    "player",
                    "player@assethub.local",
                    "独立开发者小北",
                    UserRole.USER,
                    new BigDecimal("5000.00"),
                    "主要用于购买、下载与管理已购素材。"
            );

            User player2 = upsertUser(
                    userRepository.findByUsername("player2"),
                    "player2",
                    "player2@assethub.local",
                    "玩法策划阿青",
                    UserRole.USER,
                    new BigDecimal("5000.00"),
                    "用于测试第二买家购买与买断冲突场景。"
            );

            Category texture = ensureCategory(categoryRepository, "2D贴图", "适用于角色、场景与道具贴图资源。");
            Category model = ensureCategory(categoryRepository, "3D模型", "包含角色、道具与场景模型资源。");
            Category icon = ensureCategory(categoryRepository, "图标UI", "适用于界面与交互设计的图标资源。");
            Category scene = ensureCategory(categoryRepository, "场景素材", "适用于关卡搭建与场景装饰的资源。");
            Category character = ensureCategory(categoryRepository, "角色素材", "适用于角色设计与动作展示的资源。");

            LicenseType personal = ensureLicense(licenseTypeRepository, "个人学习", "仅限个人学习与练习使用，不得用于公开商业发行。");
            LicenseType commercial = ensureLicense(licenseTypeRepository, "商业授权", "允许用于商业项目，不含二次转售权。");
            LicenseType buyout = ensureLicense(licenseTypeRepository, "买断授权", "买断成交后平台自动下架，授权范围以订单说明为准。");

            Asset knight = ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "像素骑士角色包",
                    "适用于独立 RPG 与冒险游戏的像素角色包，包含待机、移动与攻击动作。",
                    AssetType.CHARACTER,
                    new BigDecimal("68.00"),
                    "Unity, Godot",
                    "/placeholder-character.svg",
                    "sample-knight.txt",
                    "像素骑士角色包示例文件",
                    artist, character, commercial,
                    "PNG", "32x32", "不适用", "不适用", "基础动作"
            );

            Asset forest = ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "森林遗迹地编套件",
                    "适用于横版冒险与俯视角探索的森林遗迹地图拼块，包含地表、残墙与装饰件。",
                    AssetType.SCENE,
                    new BigDecimal("96.00"),
                    "Unity, Unreal",
                    "/placeholder-2d.svg",
                    "sample-forest-tiles.txt",
                    "森林遗迹地编套件示例文件",
                    artist, scene, commercial,
                    "PNG", "2048x2048", "不适用", "不适用", "无"
            );

            Asset props = ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "科幻箱体道具组",
                    "一组适用于科幻仓库、空间站与战术据点的 3D 箱体与补给道具。",
                    AssetType.MODEL_3D,
                    new BigDecimal("128.00"),
                    "Unity, Unreal",
                    "/placeholder-3d.svg",
                    "sample-sci-fi-crates.txt",
                    "科幻箱体道具组示例文件",
                    artist, model, commercial,
                    "FBX", "4K", "18400", "不适用", "无"
            );

            Asset uiIcons = ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "战术界面图标套装",
                    "面向装备、任务与状态栏设计的统一风格 UI 图标集，适合快速搭建原型。",
                    AssetType.ICON_UI,
                    new BigDecimal("52.00"),
                    "Unity, Web",
                    "/placeholder-ui.svg",
                    "sample-ui-icons.txt",
                    "战术界面图标套装示例文件",
                    artist, icon, commercial,
                    "SVG", "1024x1024", "不适用", "不适用", "无"
            );

            Asset canyon = ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "峡谷关卡灰盒场景",
                    "包含路径、桥体与高低差模块，适合动作游戏关卡快速原型搭建。",
                    AssetType.SCENE,
                    new BigDecimal("88.00"),
                    "Unreal",
                    "/placeholder-3d.svg",
                    "sample-canyon-blockout.txt",
                    "峡谷关卡灰盒场景示例文件",
                    artist, scene, personal,
                    "FBX", "2K", "12600", "不适用", "无"
            );

            Asset portraits = ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "城镇 NPC 立绘包",
                    "一组适用于城镇剧情与商店交互的角色半身立绘，包含多种职业设定。",
                    AssetType.CHARACTER,
                    new BigDecimal("74.00"),
                    "RenPy, Unity",
                    "/placeholder-character.svg",
                    "sample-npc-portraits.txt",
                    "城镇 NPC 立绘包示例文件",
                    artist, character, commercial,
                    "PNG", "2048x2048", "不适用", "不适用", "表情变体"
            );

            ensureSampleAsset(
                    assetRepository, assetSpecRepository, fileStorageService,
                    "主角 3D 买断原型",
                    "适合项目立项阶段快速验证风格的主角原型，采用买断授权，成交后自动下架。",
                    AssetType.CHARACTER,
                    new BigDecimal("399.00"),
                    "Unity, Unreal",
                    "/placeholder-character.svg",
                    "sample-buyout-hero.txt",
                    "主角 3D 买断原型示例文件",
                    artist, model, buyout,
                    "FBX", "4K", "24800", "Humanoid", "基础待机"
            );

            ensureDemoOrder(orderRepository, player, forest, 5, "DEMO-HOT-FOREST");
            ensureDemoOrder(orderRepository, player, uiIcons, 3, "DEMO-HOT-UI");
            ensureDemoOrder(orderRepository, player2, knight, 2, "DEMO-HOT-KNIGHT");
            ensureDemoOrder(orderRepository, player2, props, 1, "DEMO-HOT-PROPS");
            ensureDemoOrder(orderRepository, player, portraits, 4, "DEMO-HOT-PORTRAITS");

            ensureNotice(noticeRepository);
        };
    }

    private User upsertUser(Optional<User> optionalUser,
                            String username,
                            String email,
                            String displayName,
                            UserRole role,
                            BigDecimal balance,
                            String bio) {
        User user = optionalUser.orElseGet(User::new);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setEnabled(true);
        user.setDeleted(false);
        user.setDeletedAt(null);
        user.setVerified(true);
        user.setBalance(balance);
        user.setBio(bio);
        User saved = userRepository.save(user);
        balanceLedgerService.ensureInitialBalance(saved, balance, "演示账户初始余额");
        return saved;
    }

    private Category ensureCategory(CategoryRepository categoryRepository, String name, String description) {
        Category category = categoryRepository.findByName(name).orElseGet(Category::new);
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private LicenseType ensureLicense(LicenseTypeRepository licenseTypeRepository, String name, String description) {
        LicenseType licenseType = licenseTypeRepository.findByName(name).orElseGet(LicenseType::new);
        licenseType.setName(name);
        licenseType.setDescription(description);
        return licenseTypeRepository.save(licenseType);
    }

    private Asset ensureSampleAsset(AssetRepository assetRepository,
                                    AssetSpecRepository assetSpecRepository,
                                    FileStorageService fileStorageService,
                                    String title,
                                    String description,
                                    AssetType assetType,
                                    BigDecimal price,
                                    String engineTags,
                                    String coverImage,
                                    String fileName,
                                    String fileContent,
                                    User seller,
                                    Category category,
                                    LicenseType licenseType,
                                    String format,
                                    String textureSize,
                                    String polygonCount,
                                    String rigSupport,
                                    String animationSupport) throws IOException {
        fileStorageService.ensureFile(fileName, fileContent);

        Asset asset = assetRepository.findAll().stream()
                .filter(item -> title.equals(item.getTitle()))
                .findFirst()
                .orElseGet(Asset::new);

        asset.setTitle(title);
        asset.setDescription(description);
        asset.setAssetType(assetType);
        asset.setStatus(AssetStatus.LISTED);
        asset.setPrice(price);
        asset.setEngineTags(engineTags);
        asset.setCoverImage(coverImage);
        asset.setFilePath("/api/files/" + fileName);
        asset.setSeller(seller);
        asset.setCategory(category);
        asset.setLicenseType(licenseType);
        asset.setDeleted(false);
        asset = assetRepository.save(asset);

        AssetSpec spec = assetSpecRepository.findByAsset(asset).orElseGet(AssetSpec::new);
        spec.setAsset(asset);
        spec.setFormat(format);
        spec.setTextureSize(textureSize);
        spec.setPolygonCount(polygonCount);
        spec.setRigSupport(rigSupport);
        spec.setAnimationSupport(animationSupport);
        assetSpecRepository.save(spec);

        return asset;
    }

    private void ensureDemoOrder(OrderRepository orderRepository,
                                 User buyer,
                                 Asset asset,
                                 int quantity,
                                 String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo).orElseGet(Order::new);
        order.setOrderNo(orderNo);
        order.setBuyer(buyer);
        order.setOrderStatus(OrderStatus.PAID);
        order.setPaymentStatus(PaymentStatus.SUCCESS);
        order.setTotalAmount(asset.getPrice().multiply(BigDecimal.valueOf(quantity)));

        OrderItem orderItem;
        if (order.getItems().isEmpty()) {
            orderItem = new OrderItem();
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        } else {
            orderItem = order.getItems().get(0);
        }
        orderItem.setAsset(asset);
        orderItem.setQuantity(quantity);
        orderItem.setPrice(asset.getPrice());

        orderRepository.save(order);
    }

    private void ensureNotice(NoticeRepository noticeRepository) {
        Notice notice = noticeRepository.findAll().stream().findFirst().orElseGet(Notice::new);
        notice.setTitle("平台试运行公告");
        notice.setContent("当前平台已启用站内余额支付，并预置多条演示素材与热门销量样例，便于首页展示与流程验证。");
        notice.setStatus(NoticeStatus.PUBLISHED);
        noticeRepository.save(notice);
    }
}
