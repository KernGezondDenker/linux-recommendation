package be.linuxreco.recommendation.infrastructure.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// la route DxDiag a travers http (#80) : format de la reponse, limite de
// 64 Ko, refus propres, et RG-04. docs/securite.md cite ces tests
@WebMvcTest(HardwareController.class)
@ExtendWith(OutputCaptureExtension.class)
class HardwareControllerTest {

    private static final int KO = 1024;
    private static final String MEMOIRE = "Memory: 8192MB RAM\n";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions envoyer(String texte) throws Exception {
        return mockMvc.perform(post("/api/v1/hardware/parse-dxdiag")
                .contentType(MediaType.TEXT_PLAIN).content(texte));
    }

    // un rapport valide, complete par des espaces jusqu'a la taille voulue
    private static String rapportDe(int octets) {
        return MEMOIRE + " ".repeat(octets - MEMOIRE.length());
    }

    // --- contrat ---

    @Test
    void renvoie_les_valeurs_sous_les_noms_du_formulaire() throws Exception {
        envoyer("""
                Operating System: Windows 11 Professionnel 64-bit (10.0, Build 26200)
                       Processor: Intel(R) Core(TM) i3-2100 CPU @ 3.10GHz (4 CPUs), ~3.1GHz
                          Memory: 8192MB RAM
                       Card name: NVIDIA GeForce 405
                           Drive: C:
                     Total Space: 475.7 GB
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ramMb").value(8192))
                .andExpect(jsonPath("$.storageGb").value(475))
                .andExpect(jsonPath("$.cpuMhz").value(3100))
                .andExpect(jsonPath("$.cpuCores").value(4))
                .andExpect(jsonPath("$.cpuCoresAreLogical").value(true))
                .andExpect(jsonPath("$.is32bitOnly").value(false))
                .andExpect(jsonPath("$.hasProprietaryGpu").value(true));
    }

    // null, et non 0 ou false : le front doit savoir que la valeur manque
    @Test
    void une_valeur_absente_du_rapport_vaut_null() throws Exception {
        envoyer(MEMOIRE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpuMhz").value(Matchers.nullValue()))
                .andExpect(jsonPath("$.hasProprietaryGpu").value(Matchers.nullValue()));
    }

    // --- limite de taille ---

    @Test
    void un_rapport_de_64_ko_exactement_est_accepte() throws Exception {
        envoyer(rapportDe(64 * KO)).andExpect(status().isOk());
    }

    @Test
    void un_octet_de_trop_est_refuse() throws Exception {
        envoyer(rapportDe(64 * KO + 1)).andExpect(status().isContentTooLarge());
    }

    @Test
    void une_requete_de_65_ko_recoit_413() throws Exception {
        envoyer(rapportDe(65 * KO))
                .andExpect(status().is(413))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Le rapport dépasse 64 Ko."));
    }

    // --- refus ---

    @Test
    void un_texte_quelconque_recoit_422_sans_etre_renvoye() throws Exception {
        envoyer("bonjour, ceci n'est pas un rapport")
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("bonjour"))));
    }

    @Test
    void un_corps_vide_recoit_422() throws Exception {
        envoyer("").andExpect(status().isUnprocessableContent());
    }

    @Test
    void un_autre_format_que_du_texte_recoit_415() throws Exception {
        mockMvc.perform(post("/api/v1/hardware/parse-dxdiag")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    // --- RG-04 ---

    // les trois issues possibles : accepte, non reconnu, trop gros
    @Test
    void le_texte_du_rapport_n_apparait_jamais_dans_les_journaux(CapturedOutput journaux)
            throws Exception {
        String marque = "Machine name: PC-SECRET\n";

        envoyer(marque + MEMOIRE).andExpect(status().isOk());
        envoyer(marque).andExpect(status().isUnprocessableContent());
        envoyer(marque + rapportDe(65 * KO)).andExpect(status().isContentTooLarge());

        assertThat(journaux.getAll()).doesNotContain("PC-SECRET");
    }
}
