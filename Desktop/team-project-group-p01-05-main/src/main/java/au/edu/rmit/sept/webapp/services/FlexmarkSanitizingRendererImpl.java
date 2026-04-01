package au.edu.rmit.sept.webapp.services;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

@Component
public class FlexmarkSanitizingRendererImpl implements FlexmarkSanitizingRenderer {

    private final Parser parser = Parser.builder().build();
    private final HtmlRenderer renderer = HtmlRenderer.builder().build();

    @Override
    public String toSafeHtml(String markdown) {
        if (markdown == null) return "";

        Node document = parser.parse(markdown);
        String html = renderer.render(document);

        return Jsoup.clean(html, Safelist.basic()
                .addTags("h1","h2","h3","pre","code","ul","ol","li")
        );
    }
}
