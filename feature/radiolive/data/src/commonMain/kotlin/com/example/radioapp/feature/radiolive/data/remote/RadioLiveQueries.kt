package com.example.radioapp.feature.radiolive.data.remote

internal const val BRANDS_QUERY = """
{
  brands {
    id
    title
    baseline
    liveStream
    localRadios {
      id
      title
      liveStream
    }
  }
}
"""

internal const val RADIO_LIVE_QUERY = """
query Live(${'$'}station: StationsEnum!) {
  live(station: ${'$'}station) {
    show {
      start
      end
      ... on DiffusionStep {
        diffusion {
          title
          show { title }
        }
      }
    }
  }
}
"""
