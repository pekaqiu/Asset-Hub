package com.assethub.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "asset_spec")
public class AssetSpec extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false, unique = true)
    private Asset asset;

    @Column(length = 50)
    private String format;

    @Column(length = 50)
    private String textureSize;

    @Column(length = 50)
    private String polygonCount;

    @Column(length = 100)
    private String rigSupport;

    @Column(length = 100)
    private String animationSupport;
}

