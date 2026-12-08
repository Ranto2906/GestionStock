package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.client.TypeClient;
import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.client.TypeClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMMERCIAL', 'RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
public class ClientController {

    private final ClientService clientService;
    private final TypeClientService typeClientService;

    /**
     * Liste des clients avec pagination et recherche
     */
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long typeClientId,
            @RequestParam(required = false) Boolean actif,
            Model model) {

        Page<Client> clients;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("raisonSociale").ascending());

        if (search != null && !search.isEmpty()) {
            clients = clientService.search(search, pageRequest);
        } else if (typeClientId != null) {
            clients = clientService.findByTypeClient(typeClientId, pageRequest);
        } else if (actif != null) {
            clients = clientService.findByActif(actif, pageRequest);
        } else {
            clients = clientService.findAll(pageRequest);
        }

        model.addAttribute("clients", clients);
        model.addAttribute("typesClient", typeClientService.findAll());
        model.addAttribute("search", search);
        model.addAttribute("typeClientId", typeClientId);
        model.addAttribute("actif", actif);
        model.addAttribute("pageTitle", "Gestion des Clients");
        model.addAttribute("currentPage", "clients");

        return "clients/list";
    }

    /**
     * Formulaire de création d'un client
     */
    @GetMapping({ "/nouveau", "/new" })
    public String showCreateForm(Model model) {
        model.addAttribute("client", new Client());
        model.addAttribute("typesClient", typeClientService.findAll());
        model.addAttribute("pageTitle", "Nouveau Client");
        model.addAttribute("currentPage", "clients");
        model.addAttribute("isEdit", false);
        return "clients/form";
    }

    /**
     * Formulaire de modification d'un client
     */
    @GetMapping("/{id}/modifier")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return clientService.findById(id)
                .map(client -> {
                    model.addAttribute("client", client);
                    model.addAttribute("typesClient", typeClientService.findAll());
                    model.addAttribute("pageTitle", "Modifier Client - " + client.getRaisonSociale());
                    model.addAttribute("currentPage", "clients");
                    model.addAttribute("isEdit", true);
                    return "clients/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Client non trouvé");
                    return "redirect:/clients";
                });
    }

    /**
     * Détails d'un client
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return clientService.findById(id)
                .map(client -> {
                    model.addAttribute("client", client);
                    model.addAttribute("commandes", clientService.getCommandesClient(id));
                    model.addAttribute("factures", clientService.getFacturesClient(id));
                    model.addAttribute("statistiques", clientService.getStatistiquesClient(id));
                    model.addAttribute("pageTitle", "Client - " + client.getRaisonSociale());
                    model.addAttribute("currentPage", "clients");
                    return "clients/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Client non trouvé");
                    return "redirect:/clients";
                });
    }

    /**
     * Enregistrer un client (création ou modification)
     */
    @PostMapping({ "/enregistrer", "/save" })
    public String save(@ModelAttribute Client client,
            @RequestParam Long typeClientId,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Erreur de validation");
            return "redirect:/clients/nouveau";
        }

        try {
            // Associer le type client
            TypeClient typeClient = typeClientService.findById(typeClientId)
                    .orElseThrow(() -> new RuntimeException("Type client non trouvé"));
            client.setTypeClient(typeClient);

            // Générer le code client si nouveau
            if (client.getIdClient() == null && (client.getCodeClient() == null || client.getCodeClient().isEmpty())) {
                client.setCodeClient(clientService.generateCode());
            }

            Client saved = clientService.save(client);
            redirectAttributes.addFlashAttribute("success",
                    client.getIdClient() == null ? "Client créé avec succès" : "Client modifié avec succès");
            return "redirect:/clients/" + saved.getIdClient();
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement du client", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/clients/nouveau";
        }
    }

    /**
     * Activer/Désactiver un client
     */
    @PostMapping("/{id}/toggle-actif")
    public String toggleActif(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.toggleActif(id);
            redirectAttributes.addFlashAttribute("success", "Statut du client modifié");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/clients";
    }

    /**
     * Désactiver un client
     */
    @PostMapping("/{id}/desactiver")
    public String desactiver(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.findById(id).ifPresent(client -> {
                client.setActif(false);
                clientService.save(client);
            });
            redirectAttributes.addFlashAttribute("success", "Client désactivé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/clients/" + id;
    }

    /**
     * Activer un client
     */
    @PostMapping("/{id}/activer")
    public String activer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.findById(id).ifPresent(client -> {
                client.setActif(true);
                clientService.save(client);
            });
            redirectAttributes.addFlashAttribute("success", "Client activé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/clients/" + id;
    }

    /**
     * Mise à jour d'un client (route alternative)
     */
    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
            @ModelAttribute Client client,
            @RequestParam Long typeClientId,
            RedirectAttributes redirectAttributes) {
        client.setIdClient(id);
        return save(client, typeClientId, null, redirectAttributes);
    }

    /**
     * Supprimer un client
     */
    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasAnyRole('RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Client supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer ce client: " + e.getMessage());
        }
        return "redirect:/clients";
    }

    /**
     * API - Recherche de clients (pour autocomplete)
     */
    @GetMapping("/api/search")
    @ResponseBody
    public List<Client> searchApi(@RequestParam String q) {
        return clientService.searchByRaisonSocialeOrCode(q);
    }
}
