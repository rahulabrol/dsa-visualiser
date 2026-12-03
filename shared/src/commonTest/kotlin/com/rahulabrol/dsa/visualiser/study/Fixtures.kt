package com.rahulabrol.dsa.visualiser.study

import com.rahulabrol.dsa.visualiser.study.Tier.ADVANCED
import com.rahulabrol.dsa.visualiser.study.Tier.CORE
import com.rahulabrol.dsa.visualiser.study.Tier.STANDARD

fun topic(id: String, tier: Tier, vararg prerequisites: String): Topic =
    DsaCurriculum.topic(id, tier, *prerequisites)

fun unit(id: String, vararg topics: Topic) = DsaCurriculum.unit(id, *topics)

/** The real course structure: plans are tested against what students will get. */
val RealisticCurriculum = DsaCurriculum.curriculum

/** Two small units; enough to reason about exact days by hand. */
val SmallCurriculum = Curriculum(
    listOf(
        unit("u1", topic("a", CORE), topic("b", STANDARD, "a")),
        unit("u2", topic("c", CORE, "a"), topic("d", ADVANCED, "c")),
    ),
)
