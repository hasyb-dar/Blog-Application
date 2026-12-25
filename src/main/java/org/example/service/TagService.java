package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Post;
import org.example.entity.Tag;
import org.example.repository.TagRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    public List<Tag> findAll() {
        return tagRepository.findAll(Sort.by("name"));
    }

    public Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tag not found"));
    }

    @Transactional
    public String rename(Long id, String newName) {
        Tag tag = findById(id);
        String name = newName == null ? "" : newName.trim().toLowerCase();

        boolean taken = tagRepository.findByNameIgnoreCase(name)
                .filter(other -> !other.getId().equals(id))
                .isPresent();
        if (taken) {
            return "A tag named '" + name + "' already exists";
        }
        tag.setName(name);          // existing row, so this is an UPDATE
        tagRepository.save(tag);
        return null;
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = findById(id);
        tagRepository.removeFromAllPosts(id);
        tagRepository.delete(tag);
    }
}
