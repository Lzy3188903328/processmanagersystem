    import re
    import jieba
    import networkx as nx
    from sklearn.feature_extraction.text import TfidfVectorizer
    from sklearn.metrics.pairwise import cosine_similarity


    stopwords = {
        "的", "了", "和", "是", "在", "对", "将", "以及", "与", "也", "有",
        "为", "中", "从", "等", "并", "上", "就", "而", "及", "或"
    }


    def clean_text(text):
        """清洗原始新闻文本"""
        text = re.sub(r"<[^>]+>", "", text)
        text = re.sub(r"\s+", "", text)
        text = re.sub(r"[责任编辑：.*?]|来源：.*?", "", text)
        return text


    def split_sentences(text):
        """按照中文标点进行分句，并过滤过短句子"""
        sentences = re.split(r"[。！？；]", text)
        sentences = [s.strip() for s in sentences if len(s.strip()) >= 8]
        return sentences


    def tokenize(sentence):
        """jieba分词并过滤停用词"""
        words = jieba.lcut(sentence)
        words = [w for w in words if w not in stopwords and len(w.strip()) > 1]
        return words


    def extract_keywords(text, top_k=8):
        """基于TF-IDF提取关键词"""
        words = tokenize(text)
        word_text = " ".join(words)

        vectorizer = TfidfVectorizer()
        tfidf = vectorizer.fit_transform([word_text])
        feature_names = vectorizer.get_feature_names_out()
        scores = tfidf.toarray()[0]

        word_scores = list(zip(feature_names, scores))
        word_scores = sorted(word_scores, key=lambda x: x[1], reverse=True)

        return [word for word, score in word_scores[:top_k]]


    def textrank_summary(text, top_n=3):
        """基于TextRank生成三句摘要"""
        text = clean_text(text)
        sentences = split_sentences(text)

        if len(sentences) <= top_n:
            return sentences

        sentence_words = [" ".join(tokenize(sentence)) for sentence in sentences]

        vectorizer = TfidfVectorizer()
        sentence_vectors = vectorizer.fit_transform(sentence_words)

        similarity_matrix = cosine_similarity(sentence_vectors)

        graph = nx.from_numpy_array(similarity_matrix)
        scores = nx.pagerank(graph)

        ranked_sentences = sorted(
            ((scores[i], i, sentences[i]) for i in range(len(sentences))),
            reverse=True
        )

        selected = ranked_sentences[:top_n]
        selected = sorted(selected, key=lambda x: x[1])

        summary = [sentence for score, index, sentence in selected]
        return summary


    if __name__ == "__main__":
        news_text = """
        近日，某市发布新的公共服务数字化建设方案。方案提出，将进一步整合政务服务平台，
        推动教育、医疗、社保等事项实现线上办理。相关负责人表示，数字化改革能够减少群众
        排队时间，提高办事效率。未来，该市还将建设统一的数据共享平台，推动更多服务事项
        跨部门协同办理。专家认为，这一举措有助于提升城市治理能力，也能增强公共服务的
        便利性和公平性。
        """

        keywords = extract_keywords(news_text)
        summary = textrank_summary(news_text)

        print("关键词：", keywords)
        print("摘要：")
        for sentence in summary:
            print(sentence)
