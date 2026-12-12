---
layout: single
classes: wide
title: Scene-It
excerpt: Scene-It is a movie review, tracking, and discovery system that helps movie lovers decide what movie to watch.
header:
  overlay_color: "#1e6091"
---

<style>
  @media (min-width: 64em) {
    .wide .page,
    .wide .page__related {
      padding-right: 0 !important;
      float: none !important;
      margin-left: auto !important;
      margin-right: auto !important;
      max-width: 1100px;
    }
  }
</style>

## {{ site.video.title }}

<div class="responsive-video-container" style="margin-bottom: 2em; border-radius: 8px; overflow: hidden;">
  <iframe 
    src="{{ site.video.url | replace: 'watch?v=', 'embed/' }}" 
    frameborder="0" 
    allowfullscreen>
  </iframe>
</div>


<hr style="border: 0; border-top: 1px solid #000; height: 1px;">

## Vision Statement

{{ site.vision_statement | markdownify }}

<hr style="border: 0; border-top: 1px solid #000; height: 1px;">

## Intended Users

{{ site.intended_users | markdownify }}

<hr style="border: 0; border-top: 1px solid #000; height: 1px;">

## Overview of Major Features

{{ site.overview_of_major_features | markdownify }}

<hr style="border: 0; border-top: 1px solid #000; height: 1px;">

## Meet the Developers

<ul style="list-style: none; padding-left: 0;">
{% for dev in site.developers %}
  <li style="margin-bottom: 2em; display: flex; align-items: flex-start; gap: 1.2em;">
    <img src="{{ dev.image | relative_url }}" alt="{{ dev.name }}" style="width: 80px; height: 80px; object-fit: cover; border-radius: 50%; flex-shrink: 0;">
    <div>
      <strong>{{ dev.name }}</strong>
      <br><span style="opacity: 0.9;"><strong>Role and contribution:</strong> {{ dev.role }}</span>

      {% if dev.Favourite_movie %}
        <br><span style="opacity: 0.9;"><strong>Favourite movie:</strong> {{ dev.Favourite_movie }}</span>
        {% if dev.movie_poster %}
          <img src="{{ dev.movie_poster | relative_url }}" alt="{{ dev.Favourite_movie }}" style="width: 160px; height: auto; display: block; margin-top: 0.5em; border-radius: 4px;">
        {% endif %}
      {% endif %}
    </div>
  </li>
{% endfor %}
</ul>

<hr style="border: 0; border-top: 1px solid #000; height: 1px;">

## Development Postmortem

{{ site.development_postmortem | markdownify }}
