package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArticleCategory
import com.example.data.HealthArticle
import com.example.ui.components.ClasCard
import com.example.ui.components.ClasEmptyStateCard
import com.example.ui.components.ClasScreenTopBar
import com.example.ui.components.PhaseBadgePill
import com.example.ui.components.WellnessDisclaimerBanner
import com.example.ui.theme.ClasTheme
import com.example.viewmodel.ClasUiState

@Composable
fun LearnScreen(
    state: ClasUiState,
    onSelectCategory: (ArticleCategory) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenArticle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ClasTheme.extendedColors
    val heroArticle = state.articles.firstOrNull { it.isHero }
    val filtered = state.filteredArticles

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ext.heroBrush),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "تعلّمي",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "مقالات هادئة وموثوقة بلغة بسيطة لصحة المرأة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Featured Editorial Hero Banner
        if (heroArticle != null && state.selectedArticleCategory == ArticleCategory.ALL) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(210.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onOpenArticle(heroArticle.id) }
                        .testTag("learn_hero_article"),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_learn_hero),
                        contentDescription = stringResource(R.string.cd_learn_hero),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC2A121C))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                    ) {
                        PhaseBadgePill(
                            label = "مقال مميز • ${heroArticle.readMinutes} دقائق",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = heroArticle.titleAr,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ArticleCategory.entries) { cat ->
                    val selected = cat == state.selectedArticleCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.labelAr, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("learn_category_${cat.name.lowercase()}"),
                    )
                }
            }
        }

        // Article Cards
        if (filtered.isEmpty()) {
            item {
                ClasEmptyStateCard(
                    icon = Icons.Outlined.MenuBook,
                    title = "لا توجد مقالات في هذا القسم حالياً",
                    message = "اختاري تصنيفاً آخر لاستعراض بقية المقالات التوعوية.",
                    actionLabel = "عرض جميع المقالات",
                    onAction = { onSelectCategory(ArticleCategory.ALL) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        } else {
            items(filtered, key = { it.id }) { article ->
                ArticleCardItem(
                    article = article,
                    onClick = { onOpenArticle(article.id) },
                    onToggleBookmark = { onToggleBookmark(article.id) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        item {
            WellnessDisclaimerBanner(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ArticleCardItem(
    article: HealthArticle,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ClasCard(
        onClick = onClick,
        modifier = modifier.testTag("article_card_${article.id}"),
        padding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(
                    id = if (article.useAlternateArt) R.drawable.img_article_cycle else R.drawable.img_learn_hero
                ),
                contentDescription = article.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(18.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = article.category.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${article.readMinutes} د",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = article.summaryAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_${article.id}"),
            ) {
                Icon(
                    imageVector = if (article.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (article.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ArticleDetailScreen(
    article: HealthArticle,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = article.category.labelAr,
            subtitle = "قراءة توعوية • ${article.readMinutes} دقائق",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("detail_bookmark_button"),
                ) {
                    Icon(
                        imageVector = if (article.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Image(
                    painter = painterResource(
                        id = if (article.useAlternateArt) R.drawable.img_article_cycle else R.drawable.img_learn_hero
                    ),
                    contentDescription = article.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(26.dp)),
                )
            }
            item {
                Text(
                    text = article.titleAr,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = article.summaryAr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            article.sections.forEach { (heading, body) ->
                item {
                    ClasCard {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            item {
                WellnessDisclaimerBanner()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
