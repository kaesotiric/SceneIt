---
layout: single
classes: wide
title: "Scene-It"
excerpt: "Scene-It is a movie review, tracking, and discovery system that helps movie lovers decide what movie to watch."
header:
  overlay_color: "#1e6091"
---

## {{ site.video.title }}

<div style="position: relative; padding-bottom: 56.25%; height: 0; overflow: hidden; margin-bottom: 2em; border-radius: 8px;">
  <iframe 
    src="{{ site.video.url | replace: 'watch?v=', 'embed/' }}" 
    style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: 0;" 
    allowfullscreen>
  </iframe>
</div>

## Vision Statement

{{ site.vision_statement | markdownify }}

## Intended Users

{{ site.intended_users | markdownify }}

## Overview of Major Features

{{ site.overview_of_major_features | markdownify }}

## Meet the Developers

<ul>
{% for dev in site.developers %}
  <li style="margin-bottom: 1.5em;">
    <strong>{{ dev.name }}</strong>
    <br><span style="opacity: 0.9;"><strong>Role and contribution:</strong> {{ dev.role }}</span>
    <br><span style="opacity: 0.9;"><strong>Technical Skill Gained:</strong> {{ dev.technical_skill_gained }}</span>
  </li>
{% endfor %}
</ul>

## Development Postmortem

{{ site.development_postmortem | markdownify }}
