package com.x.timeline.controller

import com.x.timeline.dto.TimelineResponse
import com.x.timeline.service.TimelineService
import kotlinx.coroutines.runBlocking
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/timeline")
class TimelineController(
    private val timelineService: TimelineService
) {
    @GetMapping("/{userId}")
    fun getTimeline(
        @PathVariable userId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<TimelineResponse> = runBlocking {
        val timeline = timelineService.getTimeline(userId, page, size)
        ResponseEntity.ok(timeline)
    }
}
