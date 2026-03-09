package com.example.inventory.service;

import com.example.inventory.dto.response.PageResponse;
import com.example.inventory.dto.request.ItemRequest;
import com.example.inventory.dto.response.ItemResponse;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Item;
import com.example.inventory.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final StockService stockService;

    public PageResponse<ItemResponse> findAll(int page, int size, boolean includeStock) {
        Page<Item> itemPage = itemRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()));
        return new PageResponse<>(
                itemPage.getContent().stream().map(item -> toResponse(item, includeStock)).toList(),
                itemPage.getNumber(),
                itemPage.getSize(),
                itemPage.getTotalElements(),
                itemPage.getTotalPages(),
                itemPage.isLast()
        );
    }

    public ItemResponse findById(Long id, boolean includeStock) {
        return toResponse(getEntity(id), includeStock);
    }

    public ItemResponse create(ItemRequest request) {
        Item item = Item.builder()
                .name(request.getName())
                .price(request.getPrice())
                .build();
        return toResponse(itemRepository.save(item), true);
    }

    public ItemResponse update(Long id, ItemRequest request) {
        Item item = getEntity(id);
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        return toResponse(itemRepository.save(item), true);
    }

    public void delete(Long id) {
        itemRepository.delete(getEntity(id));
    }

    public Item getEntity(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Item not found with id " + id));
    }

    private ItemResponse toResponse(Item item, boolean includeStock) {
        Long stock = includeStock ? stockService.getRemainingStock(item.getId()) : null;
        return new ItemResponse(item.getId(), item.getName(), item.getPrice(), stock);
    }
}
