package com.hachiware.scoop.domain.sticker.model

/**
 * 스티커 탭 depth 1 카테고리.
 *
 * @property label 화면에 표출하는 카테고리 이름.
 * @property apiValue 서버 API 통신에 사용하는 식별 문자열.
 * @property subCategories 해당 depth 1 카테고리에 포함되는 depth 2 하위 카테고리 목록.
 */
enum class StickerCategory(
    val label: String,
    val apiValue: String,
    val subCategories: List<StickerSubCategory>,
) {
    TRENDING(
        label = "요즘 뜨는 스티커",
        apiValue = "TRENDING",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.MEME,
            StickerSubCategory.INFINITE_CHALLENGE,
            StickerSubCategory.HACHIWARE,
            StickerSubCategory.TREND,
        ),
    ),
    YEAR_END(
        label = "연말 감성 한 스쿱",
        apiValue = "YEAR_END",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.CHRISTMAS,
            StickerSubCategory.TREE,
            StickerSubCategory.RIBBON,
            StickerSubCategory.NEW_YEAR,
            StickerSubCategory.SEASON,
        ),
    ),
    ACTIVITY(
        label = "지금 뭐 해?",
        apiValue = "ACTIVITY",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.RUNNING,
            StickerSubCategory.MUSIC,
            StickerSubCategory.TRAVEL,
            StickerSubCategory.STUDY,
            StickerSubCategory.OVERTIME,
            StickerSubCategory.CAFE,
            StickerSubCategory.FRIEND,
            StickerSubCategory.DATING,
            StickerSubCategory.GATHERING,
        ),
    ),
    MOMENT(
        label = "시간을 담아",
        apiValue = "MOMENT",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.DATE,
            StickerSubCategory.TIME,
            StickerSubCategory.WEATHER,
            StickerSubCategory.LOCATION,
            StickerSubCategory.D_DAY,
        ),
    ),
    FOOD_AND_PLAY(
        label = "먹고 놀고",
        apiValue = "FOOD_AND_PLAY",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.RESTAURANT,
            StickerSubCategory.CAFE,
            StickerSubCategory.DRINKING,
            StickerSubCategory.FOOD,
        ),
    ),
    AESTHETIC(
        label = "감성 한 조각",
        apiValue = "AESTHETIC",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.MINIMAL,
            StickerSubCategory.KITSCH,
            StickerSubCategory.VINTAGE,
            StickerSubCategory.LOVELY,
            StickerSubCategory.Y2K,
            StickerSubCategory.GLITTER,
        ),
    ),
    TEXT(
        label = "한마디 남기기",
        apiValue = "TEXT",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.KOREAN,
            StickerSubCategory.ENGLISH,
            StickerSubCategory.LETTERING,
            StickerSubCategory.SPECIAL_CHARACTER,
            StickerSubCategory.HANDWRITING,
            StickerSubCategory.SPEECH_BUBBLE,
        ),
    ),
    POINT(
        label = "사진 속 포인트",
        apiValue = "POINT",
        subCategories = listOf(
            StickerSubCategory.ALL,
            StickerSubCategory.HEART,
            StickerSubCategory.STAR,
            StickerSubCategory.RIBBON,
            StickerSubCategory.SPARKLE,
            StickerSubCategory.DOODLE,
        ),
    ),
    ME(
        label = "나만의 스티커",
        apiValue = "ME",
        subCategories = emptyList(),
    ),
    ;

    companion object {
        /** 서버에서 내려온 [apiValue]와 일치하는 [StickerCategory]를 찾는다. */
        fun fromApiValue(apiValue: String): StickerCategory? =
            entries.firstOrNull { category -> category.apiValue == apiValue }
    }
}

/**
 * 스티커 탭 depth 2 하위 카테고리.
 *
 * @property label 화면에 표출하는 하위 카테고리 이름.
 * @property apiValue 서버 API 통신에 사용하는 식별 문자열.
 */
enum class StickerSubCategory(
    val label: String,
    val apiValue: String,
) {
    ALL(label = "전체", apiValue = "ALL"),
    MEME(label = "밈", apiValue = "MEME"),
    INFINITE_CHALLENGE(label = "무한도전", apiValue = "INFINITE_CHALLENGE"),
    HACHIWARE(label = "하치와레", apiValue = "HACHIWARE"),
    TREND(label = "요즘 트렌드", apiValue = "TREND"),
    CHRISTMAS(label = "크리스마스", apiValue = "CHRISTMAS"),
    TREE(label = "트리", apiValue = "TREE"),
    RIBBON(label = "리본", apiValue = "RIBBON"),
    NEW_YEAR(label = "새해", apiValue = "NEW_YEAR"),
    SEASON(label = "시즌스티커", apiValue = "SEASON"),
    RUNNING(label = "러닝", apiValue = "RUNNING"),
    MUSIC(label = "음악", apiValue = "MUSIC"),
    TRAVEL(label = "여행", apiValue = "TRAVEL"),
    STUDY(label = "공부", apiValue = "STUDY"),
    OVERTIME(label = "야근", apiValue = "OVERTIME"),
    CAFE(label = "카페", apiValue = "CAFE"),
    FRIEND(label = "친구", apiValue = "FRIEND"),
    DATING(label = "데이트", apiValue = "DATING"),
    GATHERING(label = "모임", apiValue = "GATHERING"),
    DATE(label = "날짜", apiValue = "DATE"),
    TIME(label = "시간", apiValue = "TIME"),
    WEATHER(label = "날씨", apiValue = "WEATHER"),
    LOCATION(label = "위치", apiValue = "LOCATION"),
    D_DAY(label = "디데이", apiValue = "D_DAY"),
    RESTAURANT(label = "맛집", apiValue = "RESTAURANT"),
    DRINKING(label = "술자리", apiValue = "DRINKING"),
    FOOD(label = "음식", apiValue = "FOOD"),
    MINIMAL(label = "미니멀", apiValue = "MINIMAL"),
    KITSCH(label = "키치", apiValue = "KITSCH"),
    VINTAGE(label = "빈티지", apiValue = "VINTAGE"),
    LOVELY(label = "러블리", apiValue = "LOVELY"),
    Y2K(label = "Y2K", apiValue = "Y2K"),
    GLITTER(label = "글리터", apiValue = "GLITTER"),
    KOREAN(label = "한글", apiValue = "KOREAN"),
    ENGLISH(label = "영문", apiValue = "ENGLISH"),
    LETTERING(label = "레터링", apiValue = "LETTERING"),
    SPECIAL_CHARACTER(label = "특수문자", apiValue = "SPECIAL_CHARACTER"),
    HANDWRITING(label = "손글씨", apiValue = "HANDWRITING"),
    SPEECH_BUBBLE(label = "말풍선", apiValue = "SPEECH_BUBBLE"),
    HEART(label = "하트", apiValue = "HEART"),
    STAR(label = "별", apiValue = "STAR"),
    SPARKLE(label = "반짝이", apiValue = "SPARKLE"),
    DOODLE(label = "낙서", apiValue = "DOODLE"),
    ;

    /** 이 하위 카테고리가 속한 depth 1 [StickerCategory] 목록을 반환한다. */
    fun parentCategories(): List<StickerCategory> =
        StickerCategory.entries.filter { parent -> this in parent.subCategories }

    companion object {
        /** 서버에서 내려온 [apiValue]와 일치하는 [StickerSubCategory]를 찾는다. */
        fun fromApiValue(apiValue: String): StickerSubCategory? =
            entries.firstOrNull { subCategory -> subCategory.apiValue == apiValue }
    }
}
