package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.MenuItem;
import com.example.demo.repository.MenuItemRepository;

@Service
public class MenuItemService {

    private final MenuItemRepository menuitemrepo;

    public MenuItemService(MenuItemRepository menuitemrepo) {
        this.menuitemrepo = menuitemrepo;

    }

    public List<MenuItem> getAllMenuItems() {
        return menuitemrepo.findAll();
    }

    public MenuItem addMenuItem(MenuItem menuitem) {
        return menuitemrepo.save(menuitem);
    }

}
