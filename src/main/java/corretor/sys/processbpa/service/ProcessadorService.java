package corretor.sys.processbpa.service;

import org.springframework.stereotype.Service;
import java.nio.charset.Charset;

@Service
public class ProcessadorService {

    private final Charset ENCODING = Charset.forName("windows-1252");

    public byte[] processar(byte[] arquivoBytes) {
        String texto = new String(arquivoBytes, ENCODING);

        // 1. Regra: 99 -> 03
        texto = texto.replace("99    010", "03    010");

        // 2. Regra: Código Fixo 6500 -> 6509
        texto = texto.replace("010                                65000000",
                "010                                65090000");

        // 3. Regra: Alfabeto
        String alfabeto = "ABCDEFGHIJKLMNOPQRSTUVXYZW";
        for (char letra : alfabeto.toCharArray()) {
            texto = texto.replace("999" + letra, "081" + letra);
        }

        // 4. Regra: CEPs 3 dígitos
        String[] ceps3 = {"079", "008", "653", "092", "067", "000", "101", "094", "698", "090", "100", "472", "487", "096", "091", "081"};
        for (String ddd : ceps3) {
            texto = texto.replace("010                                        " + ddd,
                    "010                                65090000" + ddd);
        }

        // 5. Regra: CEPs 8 dígitos
        String[] ceps8 = {"65058120", "65058000", "65061850", "65066550", "65047471", "65085000", "65099070", "65058130", "65052000", "65067810", "65000000", "65060110", "65071411", "65044130", "65080140", "65052010", "65099080", "65058275", "65099130", "65052100", "65062972", "65058230", "65058140", "65047430", "65055260", "65074191", "65058320", "65075000"};
        for (String cep : ceps8) {
            texto = texto.replace("010                                " + cep, "010                                65010000");
        }

        // 6. NOVA REGRA CONDICIONAL (REGEX)
        // Explicação: Procura o código, pula 22 caracteres e troca Z000 por K137
        texto = texto.replaceAll("(0404020097)(.{22})Z000", "$1$2K137");

        return texto.getBytes(ENCODING);
    }
}