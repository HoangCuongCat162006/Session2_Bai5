package org.example.session2_bai5.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/genie")
public class GenieController {

    private static int remainingWish = 3;

    private List<String> history = new ArrayList<>();

    private List<Item> items = new ArrayList<>();

    static class Item {

        private Long id;
        private String name;
        private String status;

        public Item() {
        }

        public Item(Long id, String name, String status) {
            this.id = id;
            this.name = name;
            this.status = status;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    private void checkWish() {

        if (remainingWish <= 0) {
            history.add("Điều ước bị từ chối - hết lượt");

            throw new RuntimeException(
                    "Thần đèn đã hết lượt ước!"
            );
        }

        remainingWish--;
    }

    // Điều ước 1 - tạo item
    @PostMapping("/wish/item")
    public ResponseEntity<Item> createItem(
            @RequestBody Item item) {

        checkWish();

        if (item.getName() == null ||
                item.getName().isEmpty()) {

            throw new IllegalArgumentException(
                    "Tên item không được để trống!"
            );
        }

        item.setId((long) (items.size() + 1));

        items.add(item);

        history.add("Đã tạo item: " + item.getName());

        return new ResponseEntity<>(
                item,
                HttpStatus.CREATED
        );
    }

    // Điều ước 2 - đổi trạng thái
    @PutMapping("/wish/status/{id}")
    public ResponseEntity<Item> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        checkWish();

        Optional<Item> existingItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (existingItem.isEmpty()) {

            history.add("Không tìm thấy item id = " + id);

            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND
            );
        }

        Item item = existingItem.get();

        item.setStatus(status);

        history.add("Đã đổi trạng thái item id = " + id);

        return new ResponseEntity<>(
                item,
                HttpStatus.OK
        );
    }

    // Điều ước 3 - random info
    @GetMapping("/wish/random")
    public ResponseEntity<Map<String, String>> randomWish() {

        checkWish();

        Map<String, String> response = new HashMap<>();

        response.put(
                "message",
                "Thần đèn chúc bạn code không bug!"
        );

        history.add("Đã nhận random wish");

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }

    // Xem lịch sử điều ước
    @GetMapping("/history")
    public List<String> getHistory() {
        return history;
    }
}