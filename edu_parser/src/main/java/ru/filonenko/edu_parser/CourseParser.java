package ru.filonenko.edu_parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CourseParser {

    public List<Course> parse(String url) throws IOException {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.8")
                .header("Referer", "https://zoon.ru/")
                .timeout(10000)
                .get();

        List<Course> result = new ArrayList<>();
        Elements cards = doc.select("li.minicard-item");

        for (Element card : cards) {
            Course c = new Course();
            c.setLon(card.attr("data-lon"));
            c.setLat(card.attr("data-lat"));

            Element titleEl = card.selectFirst("a.title-link");
            if (titleEl != null) {
                c.setTitle(titleEl.text().trim());
                c.setLink(titleEl.absUrl("href"));
            }

            Elements dirEls = card.select("div.minicard-item__features a");
            List<String> dirs = new ArrayList<>();
            for (Element d : dirEls) {
                String t = d.text().trim();
                if (!t.isEmpty()) dirs.add(t);
            }
            c.setDirections(dirs);

            Element ratingEl = card.selectFirst(".minicard-item__rating .z-text--bold");
            if (ratingEl != null) c.setRating(ratingEl.text().trim());

            Element reviewsEl = card.selectFirst("div.comments");
            if (reviewsEl != null) c.setReviews(reviewsEl.text().trim());

            Element addrEl = card.selectFirst("address.minicard-item__address span.address");
            if (addrEl != null) c.setAddress(addrEl.text().trim());

            Element wtEl = card.selectFirst("div.minicard-item__work-time");
            if (wtEl != null) {
                String wt = wtEl.text().trim();
                wt = wt.replace("•", "").trim();
                c.setWorkTime(wt);
            }

            result.add(c);
        }

        return result;
    }

    public List<Course> parsePages(String baseUrl, int fromPage, int toPage) {
        List<Course> all = new ArrayList<>();
        for (int p = fromPage; p <= toPage; p++) {
            String url = baseUrl + "page-" + p + "/";
            boolean ok = false;
            for (int attempt = 1; attempt <= 2 && !ok; attempt++) {
                try {
                    all.addAll(parse(url));
                    ok = true;
                } catch (IOException e) {
                    System.out.println("Страница " + p + ", попытка " + attempt + ": " + e.getMessage());
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ignored) {}
                }
            }
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ignored) {}
        }
        return all;
    }

}