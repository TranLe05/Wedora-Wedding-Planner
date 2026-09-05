<script setup>
import WelcomeNavBar from '../components/introduction/IntroductionNavBar.vue'
import WelcomeHero from '../components/introduction/IntroductionHero.vue'
import WelcomeStats from '../components/introduction/IntroductionStats.vue'
import WelcomeFeatures from '../components/introduction/IntroductionFeatures.vue'
import WelcomeSteps from '../components/introduction/IntroductionSteps.vue'
import WelcomeCTA from '../components/introduction/IntroductionCTA.vue'
import WelcomeFooter from '../components/introduction/IntroductionFooter.vue'
</script>

<template>
  <div class="landing-page">
    <WelcomeNavBar />
    <WelcomeHero />
    <WelcomeStats />
    <WelcomeFeatures />
    <WelcomeSteps />
    <WelcomeCTA />
    <WelcomeFooter />
  </div>
</template>

<style src="../styles/IntroductionView.css"></style>
