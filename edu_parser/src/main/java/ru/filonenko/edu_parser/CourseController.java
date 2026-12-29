package ru.filonenko.edu_parser;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class CourseController {

    private static final Map<String, String> CITIES = new HashMap<>();
    static {
        CITIES.put("gorod-murom", "Муром");
        CITIES.put("gorod-aleksandrov", "Александров");
        CITIES.put("vladimir", "Владимир");
        CITIES.put("gorod-kovrov", "Ковров");
        CITIES.put("gorod-gus-hrustalnyj", "Гусь-Хрустальный");
    }
    private static final Map<String, String> CITY_PREPOSITIONAL = new HashMap<>();
    static {
        CITY_PREPOSITIONAL.put("gorod-murom", "в Муроме");
        CITY_PREPOSITIONAL.put("gorod-aleksandrov", "в Александрове");
        CITY_PREPOSITIONAL.put("vladimir", "во Владимире");
        CITY_PREPOSITIONAL.put("gorod-kovrov", "в Коврове");
        CITY_PREPOSITIONAL.put("gorod-gus-hrustalnyj", "в Гусе-Хрустальном");
    }

    private final JsonMapper mapper = JsonMapper.builder().build();

    private File dataFileFor(String city) {
        return new File("data_" + city + ".json");
    }

    private List<Course> loadFromFile(String city) {
        try {
            File f = dataFileFor(city);
            if (f.exists()) {
                return mapper.readValue(f, new TypeReference<List<Course>>() {});
            }
        } catch (Exception e) {
            System.out.println("Не удалось прочитать файл для " + city + ": " + e.getMessage());
        }
        return null;
    }

    private void saveToFile(String city, List<Course> courses) {
        try {
            File f = dataFileFor(city);
            mapper.writerWithDefaultPrettyPrinter().writeValue(f, courses);
            System.out.println("Сохранено в " + f.getName() + ": " + courses.size() + " карточек");
        } catch (Exception e) {
            System.out.println("Не удалось записать файл для " + city + ": " + e.getMessage());
        }
    }

    private List<Course> getCourses(String city) {
        List<Course> fromFile = loadFromFile(city);
        if (fromFile != null && !fromFile.isEmpty()) {
            return fromFile;
        }

        try {
            CourseParser parser = new CourseParser();

            String base = "https://zoon.ru/vladimir/" + city + "/trainings/";

            if (city.equals("vladimir")){
                base = "https://zoon.ru/" + city + "/trainings/";
            }
            List<Course> parsed = parser.parsePages(base, 2, 2);
            if (!parsed.isEmpty()) {
                saveToFile(city, parsed);
            }
            return parsed;
        } catch (Exception e) {
            System.out.println("Парсинг не удался для " + city + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @GetMapping("/courses")
    public String courses(@RequestParam(required = false, defaultValue = "gorod-murom") String city,
                          @RequestParam(required = false) String direction,
                          @RequestParam(required = false) String search,
                          @RequestParam(required = false, defaultValue = "title") String sort,
                          @RequestParam(required = false, defaultValue = "1") int page,
                          Model model) {

        List<Course> all = getCourses(city);
        List<Course> filtered = all;

        if (direction != null && !direction.isEmpty()) {
            filtered = filtered.stream()
                    .filter(c -> c.getDirections().stream()
                            .anyMatch(d -> d.equalsIgnoreCase(direction)))
                    .collect(Collectors.toList());
        }

        if (search != null && !search.isEmpty()) {
            String q = search.toLowerCase();
            filtered = filtered.stream()
                    .filter(c -> (c.getTitle() != null && c.getTitle().toLowerCase().contains(q))
                            || (c.getAddress() != null && c.getAddress().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }

        if ("rating".equals(sort)) {
            filtered = filtered.stream()
                    .sorted((a, b) -> {
                        String ra = a.getRating() == null ? "" : a.getRating();
                        String rb = b.getRating() == null ? "" : b.getRating();
                        return rb.compareTo(ra);
                    })
                    .collect(Collectors.toList());
        } else {
            filtered = filtered.stream()
                    .sorted((a, b) -> {
                        String ta = a.getTitle() == null ? "" : a.getTitle();
                        String tb = b.getTitle() == null ? "" : b.getTitle();
                        return ta.compareToIgnoreCase(tb);
                    })
                    .collect(Collectors.toList());
        }

        List<String> allDirections = all.stream()
                .flatMap(c -> c.getDirections().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        int pageSize = 9;
        int total = filtered.size();
        int totalPages = (int) Math.ceil(total / (double) pageSize);
        if (page < 1) page = 1;
        if (page > totalPages && totalPages > 0) page = totalPages;

        int from = (page - 1) * pageSize;
        int to = Math.min(from + pageSize, total);
        List<Course> pageList = (from < to) ? filtered.subList(from, to) : new ArrayList<>();

        model.addAttribute("courses", pageList);
        model.addAttribute("allDirections", allDirections);
        model.addAttribute("selectedDirection", direction);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("totalCount", total);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("cities", CITIES);
        model.addAttribute("selectedCity", city);
        model.addAttribute("selectedCityName", CITIES.getOrDefault(city, city));
        model.addAttribute("selectedCityIn",
                CITY_PREPOSITIONAL.getOrDefault(city, "в " + CITIES.getOrDefault(city, city)));

        return "courses";
    }

    @GetMapping("/refresh")
    public String refresh(@RequestParam(required = false, defaultValue = "gorod-murom") String city) {
        File f = dataFileFor(city);
        if (f.exists()) f.delete();
        return "redirect:/courses?city=" + city;
    }
}