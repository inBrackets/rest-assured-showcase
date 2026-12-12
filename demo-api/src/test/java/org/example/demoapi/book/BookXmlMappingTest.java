package org.example.demoapi.book;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.Test;

class BookXmlMappingTest {

    private final XmlMapper xmlMapper = new XmlMapper();

    @Test
    void deserializesXmlRequest() throws Exception {
        String xml = """
                <book><title>T</title><author>A</author><isbn>9780000000000</isbn>
                <publishedYear>2001</publishedYear><price>12.50</price><genre>SCIENCE</genre></book>
                """;

        BookRequest request = xmlMapper.readValue(xml, BookRequest.class);

        assertThat(request.genre()).isEqualTo(Genre.SCIENCE);
        assertThat(request.price()).isEqualByComparingTo("12.50");
    }

    @Test
    void serializesBookTagsAsWrappedTagElements() throws Exception {
        Book book = new Book(1L, "T", "A", "9780000000000", 2001, BigDecimal.ONE, Genre.SCIENCE,
                List.of("xml", "legacy"));

        String xml = xmlMapper.writeValueAsString(book);

        assertThat(xml).startsWith("<book>").contains("<tags><tag>xml</tag><tag>legacy</tag></tags>");
    }
}
