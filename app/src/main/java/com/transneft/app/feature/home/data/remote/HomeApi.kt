package com.transneft.app.feature.home.data.remote

import com.transneft.app.feature.home.data.remote.dto.AuthMeResponseDto
import com.transneft.app.feature.home.data.remote.dto.ActivityDetailsResponseDto
import com.transneft.app.feature.home.data.remote.dto.ActivityListResponseDto
import com.transneft.app.feature.home.data.remote.dto.AppealDetailsResponseDto
import com.transneft.app.feature.home.data.remote.dto.AppealListResponseDto
import com.transneft.app.feature.home.data.remote.dto.AppealTypesResponseDto
import com.transneft.app.feature.home.data.remote.dto.BasicResponseDto
import com.transneft.app.feature.home.data.remote.dto.CreateAppealRequestDto
import com.transneft.app.feature.home.data.remote.dto.CreateEventBookingRequestDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingDetailsResponseDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingListResponseDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingOptionsResponseDto
import com.transneft.app.feature.home.data.remote.dto.EventListResponseDto
import com.transneft.app.feature.home.data.remote.dto.KnowledgeBaseListResponseDto
import com.transneft.app.feature.home.data.remote.dto.NewsDetailsResponseDto
import com.transneft.app.feature.home.data.remote.dto.NewsListResponseDto
import com.transneft.app.feature.home.data.remote.dto.PreferenceCategoriesResponseDto
import com.transneft.app.feature.home.data.remote.dto.PreferenceListResponseDto
import com.transneft.app.feature.home.data.remote.dto.ReserveEventSeatRequestDto
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface HomeApi {
    @GET("app/v1/auth/me")
    suspend fun getPersonalData(): AuthMeResponseDto

    @GET("app/v1/appeals/types")
    suspend fun getAppealTypes(): AppealTypesResponseDto

    @GET("app/v1/appeals")
    suspend fun getAppeals(
        @Query("per_page") perPage: Int = 50,
    ): AppealListResponseDto

    @POST("app/v1/appeals")
    suspend fun createAppeal(
        @Body request: CreateAppealRequestDto,
    ): AppealDetailsResponseDto

    @GET("app/v1/news")
    suspend fun getNews(
        @Query("per_page") perPage: Int = 20,
    ): NewsListResponseDto

    @GET("app/v1/news/{id}")
    suspend fun getNewsDetails(
        @Path("id") id: String,
    ): NewsDetailsResponseDto

    @GET("app/v1/kb")
    suspend fun getKnowledgeBase(
        @Query("per_page") perPage: Int = 50,
    ): KnowledgeBaseListResponseDto

    @GET("app/v1/activity")
    suspend fun getActivityItems(
        @Query("per_page") perPage: Int = 50,
        @Query("include_blocks") includeBlocks: Boolean = true,
    ): ActivityListResponseDto

    @GET("app/v1/activity/{key}")
    suspend fun getActivityDetails(
        @Path("key") key: String,
    ): ActivityDetailsResponseDto

    @GET("app/v1/events")
    suspend fun getEvents(
        @Query("per_page") perPage: Int = 20,
    ): EventListResponseDto

    @GET("app/v1/events/{id}/booking-options")
    suspend fun getEventBookingOptions(
        @Path("id") id: String,
    ): EventBookingOptionsResponseDto

    @POST("app/v1/events/{id}/bookings")
    suspend fun createEventBooking(
        @Path("id") id: String,
        @Body request: CreateEventBookingRequestDto,
    ): EventBookingDetailsResponseDto

    @POST("app/v1/events/{id}/seat-reservations")
    suspend fun reserveEventSeat(
        @Path("id") id: String,
        @Body request: ReserveEventSeatRequestDto,
    ): EventBookingOptionsResponseDto

    @POST("app/v1/bookings/{id}/cancel")
    suspend fun cancelEventBooking(
        @Path("id") bookingId: String,
    ): BasicResponseDto

    @GET("app/v1/bookings")
    suspend fun getMyEventBookings(
        @Query("per_page") perPage: Int = 50,
    ): EventBookingListResponseDto

    @GET("app/v1/preferences/categories")
    suspend fun getPreferenceCategories(): PreferenceCategoriesResponseDto

    @GET("app/v1/preferences")
    suspend fun getPreferences(
        @Query("per_page") perPage: Int = 20,
        @Query("category_slug") categorySlug: String? = null,
        @Query("search") search: String? = null,
    ): PreferenceListResponseDto
}
