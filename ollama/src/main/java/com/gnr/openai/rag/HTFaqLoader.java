package com.gnr.openai.rag;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class HTFaqLoader {
    final VectorStore vectorStore;
    @Value("classpath:Heart-Thrive-AI-bot-FAQ.pdf")
    private Resource pdfHTFaqResource;

    public HTFaqLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadHTFaqPdf() {

        TikaDocumentReader reader = new TikaDocumentReader(pdfHTFaqResource);

        List<Document> docs = reader.get();

        TextSplitter textSplitter = TokenTextSplitter.builder().withChunkSize(200).withMaxNumChunks(400).build();
        vectorStore.add(textSplitter.split(docs));
    }
}
