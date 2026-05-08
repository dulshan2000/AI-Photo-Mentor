package com.aiphoto.mentor.data.mapper

import com.aiphoto.mentor.data.local.entity.PhotoCritiqueEntity
import com.aiphoto.mentor.domain.model.CategoryCritique
import com.aiphoto.mentor.domain.model.PhotoCritique

object CritiqueMapper {

    fun toEntity(domain: PhotoCritique): PhotoCritiqueEntity {
        return PhotoCritiqueEntity(
            overallScore = domain.overallScore,
            compositionScore = domain.composition.score,
            compositionCritique = domain.composition.critique,
            lightingScore = domain.lighting.score,
            lightingCritique = domain.lighting.critique,
            technicalScore = domain.technical.score,
            technicalCritique = domain.technical.critique,
            improvementSteps = domain.improvementSteps,
            localImageUri = domain.localImageUri
        )
    }

    fun toDomain(entity: PhotoCritiqueEntity): PhotoCritique {
        return PhotoCritique(
            id = entity.id,
            overallScore = entity.overallScore,
            composition = CategoryCritique(
                score = entity.compositionScore,
                critique = entity.compositionCritique
            ),
            lighting = CategoryCritique(
                score = entity.lightingScore,
                critique = entity.lightingCritique
            ),
            technical = CategoryCritique(
                score = entity.technicalScore,
                critique = entity.technicalCritique
            ),
            improvementSteps = entity.improvementSteps,
            localImageUri = entity.localImageUri
        )
    }

    fun toDomainList(entities: List<PhotoCritiqueEntity>): List<PhotoCritique> {
        return entities.map { toDomain(it) }
    }
}
