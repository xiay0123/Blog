package com.xiay.blog.search.query;

import com.google.common.collect.Maps;
import com.xiay.blog.search.index.ArticleIndex;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.index.Term;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.BoostQuery;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermQuery;

import java.io.StringReader;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class ArticleSearchQueryBuilder {

    private ArticleSearchQueryBuilder() {
    }

    public static Query build(String word, Analyzer analyzer) {
        String keyword = word == null ? "" : word.trim();
        if (keyword.isEmpty()) {
            return new BooleanQuery.Builder().build();
        }

        String[] columns = {ArticleIndex.COLUMN_TITLE, ArticleIndex.COLUMN_SUMMARY, ArticleIndex.COLUMN_CONTENT};
        Map<String, Float> boosts = Maps.newHashMap();
        boosts.put(ArticleIndex.COLUMN_TITLE, 4.0F);
        boosts.put(ArticleIndex.COLUMN_SUMMARY, 2.0F);
        boosts.put(ArticleIndex.COLUMN_CONTENT, 1.0F);

        BooleanQuery.Builder builder = new BooleanQuery.Builder();
        addParsedQuery(builder, keyword, columns, boosts, analyzer);
        addKeywordTerms(builder, keyword);
        addAnalyzedTokenQueries(builder, keyword, analyzer);
        return builder.build();
    }

    private static void addParsedQuery(BooleanQuery.Builder builder, String keyword, String[] columns,
                                       Map<String, Float> boosts, Analyzer analyzer) {
        try {
            Query query = new MultiFieldQueryParser(columns, analyzer, boosts).parse(QueryParser.escape(keyword));
            builder.add(query, BooleanClause.Occur.SHOULD);
        } catch (Exception ignored) {
            // 特殊字符解析失败时，后续 term/token 查询仍可兜底。
        }
    }

    private static void addKeywordTerms(BooleanQuery.Builder builder, String keyword) {
        String lower = keyword.toLowerCase();
        builder.add(new BoostQuery(new TermQuery(new Term(ArticleIndex.COLUMN_TITLE_LOWER, lower)), 8.0F), BooleanClause.Occur.SHOULD);
        builder.add(new BoostQuery(new TermQuery(new Term(ArticleIndex.COLUMN_TITLE, keyword)), 5.0F), BooleanClause.Occur.SHOULD);
        if (!keyword.equals(lower)) {
            builder.add(new BoostQuery(new TermQuery(new Term(ArticleIndex.COLUMN_TITLE, lower)), 3.0F), BooleanClause.Occur.SHOULD);
        }
    }

    private static void addAnalyzedTokenQueries(BooleanQuery.Builder builder, String keyword, Analyzer analyzer) {
        for (String token : analyze(keyword, analyzer)) {
            builder.add(new BoostQuery(new TermQuery(new Term(ArticleIndex.COLUMN_TITLE, token)), 3.5F), BooleanClause.Occur.SHOULD);
            builder.add(new BoostQuery(new TermQuery(new Term(ArticleIndex.COLUMN_SUMMARY, token)), 1.8F), BooleanClause.Occur.SHOULD);
            builder.add(new TermQuery(new Term(ArticleIndex.COLUMN_CONTENT, token)), BooleanClause.Occur.SHOULD);
        }
    }

    private static Set<String> analyze(String keyword, Analyzer analyzer) {
        Set<String> tokens = new LinkedHashSet<>();
        try (TokenStream tokenStream = analyzer.tokenStream(ArticleIndex.COLUMN_CONTENT, new StringReader(keyword))) {
            CharTermAttribute term = tokenStream.addAttribute(CharTermAttribute.class);
            tokenStream.reset();
            while (tokenStream.incrementToken()) {
                String token = term.toString();
                if (token != null && !token.trim().isEmpty()) {
                    tokens.add(token);
                    tokens.add(token.toLowerCase());
                }
            }
            tokenStream.end();
        } catch (Exception ignored) {
            // 分词失败不影响其他查询分支。
        }
        return tokens;
    }
}
