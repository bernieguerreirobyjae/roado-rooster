package com.cemkude2.wowrir.data.sample

import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.domain.model.SectionSpec

object SampleData {

    val sections: List<SectionSpec> = listOf(
        SectionSpec(
            index = 0,
            nameRes = R.string.section_1,
            flavourRes = R.string.flavour_1,
            colors = 4,
            moves = 18,
            eastWest = 2,
            northSouth = 1,
            crossings = 1,
            planks = 1,
            mud = 0
        ),
        SectionSpec(
            index = 1,
            nameRes = R.string.section_2,
            flavourRes = R.string.flavour_2,
            colors = 4,
            moves = 18,
            eastWest = 2,
            northSouth = 2,
            crossings = 2,
            planks = 1,
            mud = 0
        ),
        SectionSpec(
            index = 2,
            nameRes = R.string.section_3,
            flavourRes = R.string.flavour_3,
            colors = 5,
            moves = 17,
            eastWest = 3,
            northSouth = 2,
            crossings = 2,
            planks = 1,
            mud = 3
        ),
        SectionSpec(
            index = 3,
            nameRes = R.string.section_4,
            flavourRes = R.string.flavour_4,
            colors = 5,
            moves = 17,
            eastWest = 3,
            northSouth = 3,
            crossings = 3,
            planks = 2,
            mud = 4
        ),
        SectionSpec(
            index = 4,
            nameRes = R.string.section_5,
            flavourRes = R.string.flavour_5,
            colors = 5,
            moves = 16,
            eastWest = 4,
            northSouth = 3,
            crossings = 3,
            planks = 2,
            mud = 5
        ),
        SectionSpec(
            index = 5,
            nameRes = R.string.section_6,
            flavourRes = R.string.flavour_6,
            colors = 5,
            moves = 16,
            eastWest = 4,
            northSouth = 4,
            crossings = 4,
            planks = 2,
            mud = 6
        )
    )

    fun sectionAt(index: Int): SectionSpec = sections[index.coerceIn(0, sections.size - 1)]
}
