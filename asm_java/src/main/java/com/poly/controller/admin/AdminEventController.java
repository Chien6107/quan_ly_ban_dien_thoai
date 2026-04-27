package com.poly.controller.admin;

import com.poly.dao.EventDAO;
import com.poly.entity.Event;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;

@Controller
@RequestMapping("/admin/events")
public class AdminEventController {

    @Autowired
    EventDAO eventDAO;

    // Ép kiểu Date từ HTML Form (yyyy-MM-dd) sang java.util.Date
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(dateFormat, true));
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("events", eventDAO.findAll());
        return "admin/event/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("event", new Event());
        return "admin/event/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(Model model, @PathVariable("id") Integer id) {
        Event event = eventDAO.findById(id).orElse(new Event());
        model.addAttribute("event", event);
        return "admin/event/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("event") Event event) {
        eventDAO.save(event);
        return "redirect:/admin/events";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id) {
        eventDAO.deleteById(id);
        return "redirect:/admin/events";
    }
}