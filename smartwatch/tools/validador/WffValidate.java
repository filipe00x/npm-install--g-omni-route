import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

/**
 * Valida arquivos da Watch Face Format contra o XSD oficial (XSD 1.1, com o
 * Xerces), a mesma verificacao do validador do repositorio google/watchface.
 * Diferente dele, lista todos os erros de uma vez.
 *
 * Uso: java WffValidate <pasta-do-xsd>/watchface.xsd arquivo.xml [mais.xml...]
 */
public class WffValidate {
  public static void main(String[] args) throws Exception {
    if (args.length < 2) {
      System.err.println("uso: WffValidate <pasta-do-xsd>/watchface.xsd arquivo.xml...");
      System.exit(2);
    }
    SchemaFactory fabrica = SchemaFactory.newInstance("http://www.w3.org/XML/XMLSchema/v1.1");
    Schema esquema = fabrica.newSchema(new File(args[0]));
    int falhas = 0;
    for (int i = 1; i < args.length; i++) {
      final List<String> mensagens = new ArrayList<>();
      Validator validador = esquema.newValidator();
      validador.setErrorHandler(new ErrorHandler() {
        public void warning(SAXParseException e) { mensagens.add(formatar("AVISO", e)); }
        public void error(SAXParseException e) { mensagens.add(formatar("ERRO ", e)); }
        public void fatalError(SAXParseException e) { mensagens.add(formatar("FATAL", e)); }
      });
      validador.validate(new StreamSource(new File(args[i])));
      long erros = mensagens.stream().filter(m -> !m.startsWith("AVISO")).count();
      mensagens.forEach(System.out::println);
      System.out.println((erros == 0 ? "VALIDO   " : "INVALIDO ") + args[i] + " (" + erros + " erros)");
      if (erros > 0) falhas++;
    }
    System.exit(falhas == 0 ? 0 : 1);
  }

  private static String formatar(String nivel, SAXParseException e) {
    return nivel + " [linha " + e.getLineNumber() + ", coluna " + e.getColumnNumber() + "] " + e.getMessage();
  }
}
