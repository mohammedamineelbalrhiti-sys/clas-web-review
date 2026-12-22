import React from 'react';
import { Bookmark, BookOpen, Clock } from 'lucide-react';
import {
  ARTICLE_CATEGORIES,
  articleCategoryLabelAr,
  type ArticleCategory,
  type HealthArticle,
} from '../data/models';
import {
  ClasCard,
  ClasEmptyStateCard,
  ClasScreenTopBar,
  PhaseBadgePill,
  WellnessDisclaimerBanner,
} from '../components/ClasComponents';

interface LearnScreenProps {
  articles: HealthArticle[];
  selectedCategory: ArticleCategory;
  onSelectCategory: (cat: ArticleCategory) => void;
  onToggleBookmark: (id: string) => void;
  onOpenArticle: (id: string) => void;
}

export const LearnScreen: React.FC<LearnScreenProps> = ({
  articles,
  selectedCategory,
  onSelectCategory,
  onToggleBookmark,
  onOpenArticle,
}) => {
  const heroArticle = articles.find((a) => a.isHero);
  const filtered =
    selectedCategory === 'ALL'
      ? articles
      : articles.filter((a) => a.category === selectedCategory);

  return (
    <div className="screen-scroll fade-in">
      <div>
        <h1 className="t-headline-large c-on-bg">تعلّمي</h1>
        <p className="t-body-small c-muted">مقالات هادئة وموثوقة بلغة بسيطة لصحة المرأة</p>
      </div>

      {/* Featured Editorial Hero Banner */}
      {heroArticle && selectedCategory === 'ALL' && (
        <button
          type="button"
          onClick={() => onOpenArticle(heroArticle.id)}
          className="learn-hero"
          data-testid="learn_hero_article"
        >
          <img src="/assets/img_learn_hero.jpg" alt="صورة المقال المميز" />
          <div className="learn-hero-scrim">
            <div>
              <PhaseBadgePill
                label={`مقال مميز • ${heroArticle.readMinutes} دقائق`}
                containerColor="var(--primary)"
                contentColor="#ffffff"
              />
            </div>
            <h2 className="t-headline-small" style={{ color: '#ffffff' }}>
              {heroArticle.titleAr}
            </h2>
          </div>
        </button>
      )}

      {/* Category Filter Chips */}
      <div className="chip-scroll" role="tablist" aria-label="تصنيفات المقالات">
        {ARTICLE_CATEGORIES.map((cat) => {
          const selected = cat.id === selectedCategory;
          return (
            <button
              key={cat.id}
              type="button"
              role="tab"
              aria-selected={selected}
              onClick={() => onSelectCategory(cat.id)}
              className={`filter-chip ${selected ? 'selected-primary' : ''}`}
              data-testid={`learn_category_${cat.id.toLowerCase()}`}
            >
              {cat.labelAr}
            </button>
          );
        })}
      </div>

      {/* Article Cards */}
      {filtered.length === 0 ? (
        <ClasEmptyStateCard
          icon={<BookOpen size={26} />}
          title="لا توجد مقالات في هذا القسم حالياً"
          message="اختاري تصنيفاً آخر لاستعراض بقية المقالات التوعوية."
          actionLabel="عرض جميع المقالات"
          onAction={() => onSelectCategory('ALL')}
        />
      ) : (
        <div className="col gap-12">
          {filtered.map((article) => (
            <div
              key={article.id}
              className="clas-card clas-card-padded-sm row gap-12"
              data-testid={`article_card_${article.id}`}
            >
              <button
                type="button"
                onClick={() => onOpenArticle(article.id)}
                className="row gap-12 flex-1"
                style={{ textAlign: 'right' }}
              >
                <img
                  src={
                    article.useAlternateArt
                      ? '/assets/img_article_cycle.jpg'
                      : '/assets/img_learn_hero.jpg'
                  }
                  alt={article.titleAr}
                  style={{
                    width: 84,
                    height: 84,
                    borderRadius: 18,
                    objectFit: 'cover',
                    flexShrink: 0,
                  }}
                />
                <div className="flex-1">
                  <div className="row gap-8" style={{ marginBottom: 4 }}>
                    <span className="t-label-small c-primary">
                      {articleCategoryLabelAr(article.category)}
                    </span>
                    <span className="row gap-4 t-label-small c-muted">
                      <Clock size={12} />
                      {article.readMinutes} د
                    </span>
                  </div>
                  <div className="t-title-small c-on-surface">{article.titleAr}</div>
                  <p
                    className="t-body-small c-muted"
                    style={{
                      marginTop: 2,
                      display: '-webkit-box',
                      WebkitLineClamp: 2,
                      WebkitBoxOrient: 'vertical',
                      overflow: 'hidden',
                    }}
                  >
                    {article.summaryAr}
                  </p>
                </div>
              </button>
              <button
                type="button"
                onClick={() => onToggleBookmark(article.id)}
                className="icon-btn"
                aria-label="حفظ المقال"
                data-testid={`bookmark_${article.id}`}
              >
                <Bookmark
                  size={20}
                  color={article.isBookmarked ? 'var(--primary)' : 'var(--on-surface-variant)'}
                  fill={article.isBookmarked ? 'var(--primary)' : 'none'}
                />
              </button>
            </div>
          ))}
        </div>
      )}

      <WellnessDisclaimerBanner />
    </div>
  );
};

export const ArticleDetailScreen: React.FC<{
  article: HealthArticle;
  onBack: () => void;
  onToggleBookmark: () => void;
}> = ({ article, onBack, onToggleBookmark }) => (
  <div className="fade-in">
    <ClasScreenTopBar
      title={articleCategoryLabelAr(article.category)}
      subtitle={`قراءة توعوية • ${article.readMinutes} دقائق`}
      onBack={onBack}
      actions={
        <button
          type="button"
          onClick={onToggleBookmark}
          className="icon-btn"
          aria-label="حفظ المقال"
          data-testid="detail_bookmark_button"
        >
          <Bookmark
            size={21}
            color="var(--primary)"
            fill={article.isBookmarked ? 'var(--primary)' : 'none'}
          />
        </button>
      }
    />
    <div className="screen-scroll" style={{ paddingTop: 4 }}>
      <img
        src={
          article.useAlternateArt
            ? '/assets/img_article_cycle.jpg'
            : '/assets/img_learn_hero.jpg'
        }
        alt={article.titleAr}
        style={{
          width: '100%',
          height: 210,
          objectFit: 'cover',
          borderRadius: 26,
        }}
      />
      <div>
        <h1 className="t-headline-large c-on-bg">{article.titleAr}</h1>
        <p className="t-body-large c-muted" style={{ marginTop: 6 }}>
          {article.summaryAr}
        </p>
      </div>
      {article.sections.map((section) => (
        <ClasCard key={section.heading}>
          <h2 className="t-title-medium c-primary">{section.heading}</h2>
          <p className="t-body-medium c-on-surface" style={{ marginTop: 6 }}>
            {section.body}
          </p>
        </ClasCard>
      ))}
      <WellnessDisclaimerBanner />
    </div>
  </div>
);
