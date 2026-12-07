/*
The MIT License

Copyright (c) 2026 DigitalWorldPure

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
 */

package com.goldenankh.purewave.di

import com.goldenankh.data.repository.CurveRepositoryImpl
import com.goldenankh.data.repository.SampleRepositoryImpl
import com.goldenankh.data.repository.SelectedSampleRepositoryImpl
import com.goldenankh.data.repository.TracksRepositoryImpl
import com.goldenankh.domain.repository.CurveRepository
import com.goldenankh.domain.repository.SampleRepository
import com.goldenankh.domain.repository.SelectedSampleRepository
import com.goldenankh.domain.repository.TracksRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindCurveRepository(
        implementation: CurveRepositoryImpl
    ): CurveRepository

    @Binds
    abstract fun bindSampleRepository(
        implementation: SampleRepositoryImpl
    ): SampleRepository

    @Binds
    abstract fun bindTracksRepository(
        implementation: TracksRepositoryImpl
    ): TracksRepository

    @Binds
    abstract fun bindSelectedSampleRepository(
        implementation: SelectedSampleRepositoryImpl
    ): SelectedSampleRepository
}