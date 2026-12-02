package mp.jprime.files;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {FileTypeDetectorTest.Config.class})
public class FileTypeDetectorTest {
  @Configuration
  public static class Config {
  }

  @Value("classpath:files/csv.csv")
  private Resource csv_csv;
  @Value("classpath:files/json.json")
  private Resource json_json;
  @Value("classpath:files/pptx.docx")
  private Resource pptx_docx;
  @Value("classpath:files/pptx.pptx")
  private Resource pptx_pptx;
  @Value("classpath:files/sig.sig")
  private Resource sig_sig;
  @Value("classpath:files/txt.sig")
  private Resource txt_sig;
  @Value("classpath:files/txt.txt")
  private Resource txt_txt;
  @Value("classpath:files/txt.zip")
  private Resource txt_zip;
  @Value("classpath:files/txt.xml")
  private Resource txt_xml;
  @Value("classpath:files/xml.txt")
  private Resource xml_txt;
  @Value("classpath:files/xml.xml")
  private Resource xml_xml;
  @Value("classpath:files/xml_2.xml")
  private Resource xml_2_xml;
  @Value("classpath:files/zip.docx")
  private Resource zip_docx;
  @Value("classpath:files/zip.zip")
  private Resource zip_zip;

  @Test
  void test() throws IOException {
    Assertions.assertTrue(
        FileTypeDetector.isMatch("csv.csv", csv_csv.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("json.json", json_json.getInputStream())
    );
    Assertions.assertFalse(
        FileTypeDetector.isMatch("pptx.docx", pptx_docx.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("pptx.pptx", pptx_pptx.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("sig.sig", sig_sig.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("txt.sig", txt_sig.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("txt.txt", txt_txt.getInputStream())
    );
    Assertions.assertFalse(
        FileTypeDetector.isMatch("txt.zip", txt_zip.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("txt.xml", txt_xml.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("xml.txt", xml_txt.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("xml.xml", xml_xml.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("xml_2.xml", xml_2_xml.getInputStream())
    );
    Assertions.assertFalse(
        FileTypeDetector.isMatch("zip.docx", zip_docx.getInputStream())
    );
    Assertions.assertTrue(
        FileTypeDetector.isMatch("zip.zip", zip_zip.getInputStream())
    );
  }
}
