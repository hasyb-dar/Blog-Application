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
import java.util.Optional;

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
        String name = "";
        if (newName != null) {
            name = newName.trim().toLowerCase();
        }
        Optional<Tag> optionalTag = tagRepository.findByNameIgnoreCase(name);
        if (optionalTag.isPresent()) {
            Tag existingTag = optionalTag.get();
            if (!existingTag.getId().equals(id)) {
                return "A tag named '" + name + "' already exists";
            }
        }
        tag.setName(name);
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
