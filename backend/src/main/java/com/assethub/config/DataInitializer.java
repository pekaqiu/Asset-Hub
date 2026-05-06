package com.assethub.config;

import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.AssetType;
import com.assethub.domain.enums.NoticeStatus;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.AssetSpec;
import com.assethub.domain.model.Category;
import com.assethub.domain.model.LicenseType;
import com.assethub.domain.model.Notice;
import com.assethub.domain.model.User;
import com.assethub.repository.AssetRepository;
import com.assethub.repository.AssetSpecRepository;
import com.assethub.repository.CategoryRepository;
import com.assethub.repository.LicenseTypeRepository;
import com.assethub.repository.NoticeRepository;
import com.assethub.repository.UserRepository;
import com.assethub.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private static final String DEFAULT_PASSWORD = "123456";

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Bean
    CommandLineRunner initData(CategoryRepository categoryRepository,
                               LicenseTypeRepository licenseTypeRepository,
                               AssetRepository assetRepository,
                               AssetSpecRepository assetSpecRepository,
                               NoticeRepository noticeRepository,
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
                    "擅长二次元角色与场景模块化素材制作。"
            );

            upsertUser(
                    userRepository.findByUsername("player"),
                    "player",
                    "player@assethub.local",
                    "独立开发者小北",
                    UserRole.USER,
                    new BigDecimal("800.00"),
                    "主要用于购买、下载与管理已购素材。"
            );

            Category texture = ensureCategory(categoryRepository, "2D贴图", "适用于角色、场景与道具贴图资源。");
            ensureCategory(categoryRepository, "3D模型", "包含角色、道具与场景模型资源。");
            ensureCategory(categoryRepository, "图标UI", "适用于界面与交互设计的图标资源。");
            ensureCategory(categoryRepository, "场景素材", "适用于关卡搭建与场景装饰的资源。");
            Category character = ensureCategory(categoryRepository, "角色素材", "适用于角色设计与动作展示的资源。");

            ensureLicense(licenseTypeRepository, "个人学习", "仅限个人学习与练习使用，不得用于公开商业发行。");
            LicenseType commercial = ensureLicense(licenseTypeRepository, "商业授权", "允许用于商业项目，不含二次转售权。");
            ensureLicense(licenseTypeRepository, "买断授权", "买断后平台下架，授权范围以订单说明为准。");

            ensureSampleAsset(assetRepository, assetSpecRepository, fileStorageService, artist, character, commercial);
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
        return userRepository.save(user);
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

    private void ensureSampleAsset(AssetRepository assetRepository,
                                   AssetSpecRepository assetSpecRepository,
                                   FileStorageService fileStorageService,
                                   User artist,
                                   Category category,
                                   LicenseType licenseType) throws IOException {
        fileStorageService.ensureFile("sample-knight.txt", "这是示例素材包：像素骑士角色集。");

        Asset asset = assetRepository.findAll().stream()
                .filter(item -> "像素骑士角色包".equals(item.getTitle()))
                .findFirst()
                .orElseGet(Asset::new);

        asset.setTitle("像素骑士角色包");
        asset.setDescription("适用于独立 RPG 与冒险游戏的像素角色包，包含站立、行走、攻击等基础动作。");
        asset.setAssetType(AssetType.CHARACTER);
        asset.setStatus(AssetStatus.LISTED);
        asset.setPrice(new BigDecimal("68.00"));
        asset.setEngineTags("Unity, Godot");
        asset.setCoverImage("/placeholder-character.svg");
        asset.setFilePath("/api/files/sample-knight.txt");
        asset.setSeller(artist);
        asset.setCategory(category);
        asset.setLicenseType(licenseType);
        asset = assetRepository.save(asset);

        AssetSpec spec = assetSpecRepository.findByAsset(asset).orElseGet(AssetSpec::new);
        spec.setAsset(asset);
        spec.setFormat("PNG");
        spec.setTextureSize("32x32");
        spec.setAnimationSupport("基础动作");
        spec.setRigSupport("不适用");
        spec.setPolygonCount("不适用");
        assetSpecRepository.save(spec);
    }

    private void ensureNotice(NoticeRepository noticeRepository) {
        Notice notice = noticeRepository.findAll().stream().findFirst().orElseGet(Notice::new);
        notice.setTitle("平台试运行公告");
        notice.setContent("当前平台已启用站内余额支付，部分展示素材为测试数据。");
        notice.setStatus(NoticeStatus.PUBLISHED);
        noticeRepository.save(notice);
    }
}
